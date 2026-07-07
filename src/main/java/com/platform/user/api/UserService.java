package com.platform.user.api;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserService {

    UserRef createUser(UUID organizationId, String email, String displayName, ProfessionalCredential credential);

    /**
     * Assign a role, optionally scoped to a single filing (engagement-level role). Passing a null
     * {@code filingId} makes it an org-wide role.
     */
    void assignRole(UUID userId, RoleType role, UUID filingId);

    /** Deactivate a user; sessions are killed by the auth module via {@code UserDeactivated}. */
    void deactivate(UUID userId);

    Optional<UserRef> find(UUID userId);

    Optional<UserRef> findByEmail(String email);

    /**
     * Effective permissions for a user in a given scope. Org-wide roles always apply; filing-scoped
     * roles apply only when {@code filingId} matches. Passing null returns org-wide permissions only.
     */
    Set<Permission> effectivePermissions(UUID userId, UUID filingId);
}
