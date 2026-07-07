package com.platform.user.internal;

import com.platform.shared.domain.BaseEntity;
import com.platform.user.api.RoleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Binds a user to a role, optionally scoped to a single filing. A null {@code filingId} is an
 * org-wide assignment; a non-null one is an engagement-level role that applies only to that
 * filing (design 4.2: {@code user_role} optionally scoped to {@code filing_id}).
 */
@Entity
@Table(name = "user_role")
class UserRoleAssignment extends BaseEntity {

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, updatable = false, length = 32)
    private RoleType role;

    @Column(name = "filing_id", updatable = false)
    private UUID filingId;

    protected UserRoleAssignment() {
    }

    UserRoleAssignment(UUID userId, RoleType role, UUID filingId) {
        this.userId = userId;
        this.role = role;
        this.filingId = filingId;
    }

    UUID getUserId() {
        return userId;
    }

    RoleType getRole() {
        return role;
    }

    UUID getFilingId() {
        return filingId;
    }

    boolean isOrgWide() {
        return filingId == null;
    }
}
