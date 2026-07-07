package com.platform.shared.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.util.UUID;

/**
 * Base for every business row that belongs to a tenant.
 *
 * <p>Carries {@code organization_id}, which is enforced twice (design 4.1): a Hibernate filter
 * injected from the security context <i>and</i> a PostgreSQL Row-Level-Security policy on the
 * same column. Defense in depth — an application-layer bug cannot leak cross-tenant data past
 * RLS. Engagement-scoped rows additionally carry {@code filing_id}, added by their own subtype.
 */
@MappedSuperclass
public abstract class TenantScopedEntity extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    protected TenantScopedEntity() {
    }

    protected TenantScopedEntity(UUID organizationId) {
        this.organizationId = organizationId;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    protected void setOrganizationId(UUID organizationId) {
        this.organizationId = organizationId;
    }
}
