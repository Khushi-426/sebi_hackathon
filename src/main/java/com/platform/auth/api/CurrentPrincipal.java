package com.platform.auth.api;

import com.platform.user.api.Permission;

import java.util.Set;
import java.util.UUID;

/**
 * The authenticated identity bound to a request. Resolved by the auth filter from the bearer
 * token and readable by every module without importing auth internals.
 *
 * <p>{@code permissions} are the org-wide (coarse) capabilities captured at login for RBAC
 * method-security checks; filing-scoped (fine) authorization is re-evaluated per request against
 * the engagement and the user's filing-scoped roles.
 */
public record CurrentPrincipal(
        UUID userId,
        UUID organizationId,
        String email,
        UUID sessionId,
        Set<Permission> permissions) {

    public boolean has(Permission permission) {
        return permissions.contains(permission);
    }
}
