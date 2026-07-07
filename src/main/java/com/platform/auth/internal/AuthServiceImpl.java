package com.platform.auth.internal;

import com.platform.audit.api.AuditAction;
import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.auth.api.AuthService;
import com.platform.auth.api.AuthenticationException;
import com.platform.auth.api.CurrentPrincipal;
import com.platform.shared.id.Uuid7;
import com.platform.shared.tenant.TenantContext;
import com.platform.user.api.Permission;
import com.platform.user.api.RoleType;
import com.platform.user.api.UserRef;
import com.platform.user.api.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
class AuthServiceImpl implements AuthService {

    private static final SecureRandom TOKEN_RANDOM = new SecureRandom();
    private static final Base64.Encoder TOKEN_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final UserService userService;
    private final CredentialRepository credentialRepository;
    private final SessionMetadataRepository sessionMetadataRepository;
    private final MfaEnrollmentRepository mfaRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionStore sessionStore;
    private final TotpVerifier totpVerifier;
    private final AuditService auditService;
    private final AuthProperties properties;

    AuthServiceImpl(
            UserService userService,
            CredentialRepository credentialRepository,
            SessionMetadataRepository sessionMetadataRepository,
            MfaEnrollmentRepository mfaRepository,
            PasswordEncoder passwordEncoder,
            SessionStore sessionStore,
            TotpVerifier totpVerifier,
            AuditService auditService,
            AuthProperties properties) {
        this.userService = userService;
        this.credentialRepository = credentialRepository;
        this.sessionMetadataRepository = sessionMetadataRepository;
        this.mfaRepository = mfaRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionStore = sessionStore;
        this.totpVerifier = totpVerifier;
        this.auditService = auditService;
        this.properties = properties;
    }

    @Override
    // Deliberately NOT @Transactional: each audit write (including LOGIN_FAILED) commits in its
    // own transaction via AuditService, so a failed login is still recorded when we throw.
    public IssuedSession authenticate(String email, String rawPassword, String totpCode) {
        Optional<UserRef> maybeUser = userService.findByEmail(email);

        // Bind an audit context: the claimed user if known, else SYSTEM for the failure record.
        if (maybeUser.isPresent()) {
            UserRef u = maybeUser.get();
            TenantContext.set(u.organizationId(), u.id(), TenantContext.PrincipalType.USER);
        } else {
            TenantContext.setSystem();
        }
        try {
            UserRef user = maybeUser.filter(UserRef::active)
                    .orElseThrow(() -> failLogin(null));

            Credential credential = credentialRepository.findByUserId(user.id())
                    .orElseThrow(() -> failLogin(user.id()));
            if (!passwordEncoder.matches(rawPassword, credential.getPasswordHash())) {
                throw failLogin(user.id());
            }

            enforceMfaIfRequired(user, totpCode);

            CurrentPrincipal principal = issueSession(user);
            String token = newToken();
            sessionStore.store(token, principal, Duration.ofSeconds(properties.getSessionTtlSeconds()));

            auditService.record(new AuditEntry(
                    AuditAction.LOGIN_SUCCEEDED, "session_metadata", principal.sessionId(),
                    null, null, null, null));
            return new IssuedSession(token, principal);
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public Optional<CurrentPrincipal> resolve(String sessionToken) {
        return sessionStore.resolve(sessionToken, Duration.ofSeconds(properties.getSessionIdleTtlSeconds()));
    }

    @Override
    @Transactional
    public void revoke(String sessionToken) {
        Optional<CurrentPrincipal> principal = sessionStore.resolve(sessionToken, Duration.ofSeconds(1));
        sessionStore.revoke(sessionToken);
        principal.ifPresent(p -> {
            sessionMetadataRepository.findById(p.sessionId())
                    .ifPresent(meta -> {
                        meta.revoke(Instant.now());
                        sessionMetadataRepository.save(meta);
                    });
            TenantContext.set(p.organizationId(), p.userId(), TenantContext.PrincipalType.USER);
            try {
                auditService.record(new AuditEntry(
                        AuditAction.SESSION_REVOKED, "session_metadata", p.sessionId(), null, null, null, "logout"));
            } finally {
                TenantContext.clear();
            }
        });
    }

    @Override
    @Transactional
    public void revokeAllForUser(UUID userId) {
        sessionStore.revokeAllForUser(userId);
        sessionMetadataRepository.findByUserIdAndRevokedAtIsNull(userId).forEach(meta -> {
            meta.revoke(Instant.now());
            sessionMetadataRepository.save(meta);
        });
    }

    @Override
    public Optional<CurrentPrincipal> currentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CurrentPrincipal principal) {
            return Optional.of(principal);
        }
        return Optional.empty();
    }

    private CurrentPrincipal issueSession(UserRef user) {
        Set<Permission> permissions = userService.effectivePermissions(user.id(), null);
        UUID sessionId = Uuid7.next();
        sessionMetadataRepository.save(
                new SessionMetadata(sessionId, user.id(), user.organizationId(), null, null));
        return new CurrentPrincipal(user.id(), user.organizationId(), user.email(), sessionId, permissions);
    }

    private void enforceMfaIfRequired(UserRef user, String totpCode) {
        boolean mfaRequired = user.roles().stream().anyMatch(this::requiresMfa);
        if (!mfaRequired) {
            return;
        }
        MfaEnrollment enrollment = mfaRepository.findByUserId(user.id())
                .filter(MfaEnrollment::isConfirmed)
                .orElseThrow(() -> failLogin(user.id()));
        if (!totpVerifier.verify(enrollment.getSecret(), totpCode, Instant.now())) {
            throw failLogin(user.id());
        }
    }

    private boolean requiresMfa(RoleType role) {
        return properties.getMfaRequiredRoles().contains(role);
    }

    private AuthenticationException failLogin(UUID userId) {
        auditService.record(new AuditEntry(
                AuditAction.LOGIN_FAILED, "app_user", userId, null, null, null, null));
        return new AuthenticationException("Authentication failed");
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        TOKEN_RANDOM.nextBytes(bytes);
        return TOKEN_ENCODER.encodeToString(bytes);
    }
}
