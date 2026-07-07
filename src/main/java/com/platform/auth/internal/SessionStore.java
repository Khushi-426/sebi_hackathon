package com.platform.auth.internal;

import com.platform.auth.api.CurrentPrincipal;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Abstraction over the opaque-session backing store. The production implementation is Redis;
 * hiding it behind this interface keeps the auth service testable and lets the store be swapped
 * (e.g. for an OIDC provider during the auth-module extraction, design 3.1).
 *
 * <p>Every method may throw {@link com.platform.auth.api.SessionStoreUnavailableException} — the
 * caller must treat that as fail-closed, never as "no session".
 */
interface SessionStore {

    void store(String token, CurrentPrincipal principal, Duration ttl);

    /** Resolve a token to its principal, sliding the TTL on a hit. */
    Optional<CurrentPrincipal> resolve(String token, Duration slideTtl);

    void revoke(String token);

    void revokeAllForUser(UUID userId);
}
