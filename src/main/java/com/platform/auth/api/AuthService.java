package com.platform.auth.api;

import java.util.Optional;
import java.util.UUID;

/**
 * Authentication and session lifecycle (design 3.1). REST surface: {@code /api/v1/auth/**}.
 */
public interface AuthService {

    /**
     * Authenticate a user and issue an opaque session token.
     *
     * @param totpCode the current TOTP code, required for MFA-mandatory roles; may be null otherwise
     * @throws AuthenticationException on bad credentials, deactivated user, or missing/invalid MFA
     */
    IssuedSession authenticate(String email, String rawPassword, String totpCode);

    /** Resolve a bearer token to its principal, sliding the session's TTL. Empty if invalid/expired. */
    Optional<CurrentPrincipal> resolve(String sessionToken);

    /** Revoke a single session (logout). Idempotent. */
    void revoke(String sessionToken);

    /** Revoke every session for a user (deactivation, forced logout). */
    void revokeAllForUser(UUID userId);

    /** The principal bound to the current request, if any. */
    Optional<CurrentPrincipal> currentPrincipal();

    /**
     * @param token opaque bearer token the client presents on every subsequent request
     * @param principal the resolved identity
     */
    record IssuedSession(String token, CurrentPrincipal principal) {
    }
}
