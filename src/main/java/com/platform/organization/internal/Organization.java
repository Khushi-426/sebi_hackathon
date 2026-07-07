package com.platform.organization.internal;

import com.platform.organization.api.OrganizationType;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;

/** The tenant root. Its {@code id} is the {@code organization_id} every business row carries. */
@Entity
@Table(name = "organization")
class Organization extends BaseEntity {

    @Column(name = "name", nullable = false, length = 256)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, updatable = false, length = 32)
    private OrganizationType type;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Organization() {
    }

    Organization(String name, OrganizationType type) {
        this.name = name;
        this.type = type;
    }

    String getName() {
        return name;
    }

    OrganizationType getType() {
        return type;
    }

    boolean isDeleted() {
        return deletedAt != null;
    }
}
