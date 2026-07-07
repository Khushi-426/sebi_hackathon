package com.platform.user.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.organization.api.OrganizationService;
import com.platform.user.api.Permission;
import com.platform.user.api.ProfessionalCredential;
import com.platform.user.api.RoleType;
import com.platform.user.api.UserRef;
import com.platform.user.api.UserService;
import com.platform.user.events.UserCreated;
import com.platform.user.events.UserDeactivated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
class UserServiceImpl implements UserService {

    private final AppUserRepository userRepository;
    private final UserRoleRepository roleRepository;
    private final OrganizationService organizationService;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    UserServiceImpl(
            AppUserRepository userRepository,
            UserRoleRepository roleRepository,
            OrganizationService organizationService,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.organizationService = organizationService;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public UserRef createUser(
            UUID organizationId, String email, String displayName, ProfessionalCredential credential) {
        organizationService.require(organizationId); // fail fast on unknown tenant
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            throw new IllegalArgumentException("Email already registered: " + email);
        });

        ProfessionalCredential cred = credential == null ? ProfessionalCredential.NONE : credential;
        AppUser user = userRepository.save(new AppUser(
                organizationId, email, displayName,
                cred.caMembershipNo(), cred.csMembershipNo(), cred.din()));

        auditService.record(AuditEntry.created("app_user", user.getId(), email));
        events.publishEvent(new UserCreated(user.getId(), organizationId, email));
        return toRef(user, List.of());
    }

    @Override
    @Transactional
    public void assignRole(UUID userId, RoleType role, UUID filingId) {
        AppUser user = requireUser(userId);
        if (roleRepository.existsByUserIdAndRoleAndFilingId(userId, role, filingId)) {
            return; // idempotent
        }
        roleRepository.save(new UserRoleAssignment(userId, role, filingId));
        auditService.record(AuditEntry.updated(
                "app_user", user.getId(), null, "role+" + role + (filingId == null ? "" : "@" + filingId)));
    }

    @Override
    @Transactional
    public void deactivate(UUID userId) {
        AppUser user = requireUser(userId);
        if (!user.isActive()) {
            return;
        }
        user.deactivate();
        userRepository.save(user);
        auditService.record(AuditEntry.transition("app_user", userId, "deactivated"));
        events.publishEvent(new UserDeactivated(userId, user.getOrganizationId()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserRef> find(UUID userId) {
        return userRepository.findById(userId).map(u -> toRef(u, roleRepository.findByUserId(userId)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserRef> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .map(u -> toRef(u, roleRepository.findByUserId(u.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Permission> effectivePermissions(UUID userId, UUID filingId) {
        Set<Permission> permissions = EnumSet.noneOf(Permission.class);
        for (UserRoleAssignment assignment : roleRepository.findByUserId(userId)) {
            boolean applies = assignment.isOrgWide()
                    || (filingId != null && filingId.equals(assignment.getFilingId()));
            if (applies) {
                permissions.addAll(assignment.getRole().permissions());
            }
        }
        return permissions;
    }

    private AppUser requireUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown user: " + userId));
    }

    private static UserRef toRef(AppUser user, List<UserRoleAssignment> assignments) {
        Set<RoleType> orgWideRoles = assignments.stream()
                .filter(UserRoleAssignment::isOrgWide)
                .map(UserRoleAssignment::getRole)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(RoleType.class)));
        return new UserRef(
                user.getId(),
                user.getOrganizationId(),
                user.getEmail(),
                user.getDisplayName(),
                new ProfessionalCredential(user.getCaMembershipNo(), user.getCsMembershipNo(), user.getDin()),
                orgWideRoles,
                user.isActive());
    }
}
