package com.platform.organization.api;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationService {

    OrganizationRef create(String name, OrganizationType type);

    Optional<OrganizationRef> find(UUID organizationId);

    /** @throws IllegalArgumentException if the org does not exist */
    OrganizationRef require(UUID organizationId);
}
