package com.platform.user.api;

import java.util.Set;
import java.util.UUID;

/**
 * Cross-module reference to a user. Other modules hold {@code UserRef}, never the entity, so the
 * user/auth/org cluster can be extracted into an identity service later (design 3.3).
 *
 * @param roles org-level roles held by the user (filing-scoped roles are resolved separately)
 */
public record UserRef(
        UUID id,
        UUID organizationId,
        String email,
        String displayName,
        ProfessionalCredential credential,
        Set<RoleType> roles,
        boolean active) {
}
