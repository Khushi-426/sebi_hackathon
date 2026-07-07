package com.platform.organization.api;

import java.util.UUID;

/**
 * A stable, cross-module reference to an organization. Other modules hold {@code OrganizationRef}
 * DTOs rather than the {@code Organization} entity, so the org module can be extracted into an
 * identity service later without changing its callers (design 3.2 extraction path).
 */
public record OrganizationRef(UUID id, String name, OrganizationType type) {
}
