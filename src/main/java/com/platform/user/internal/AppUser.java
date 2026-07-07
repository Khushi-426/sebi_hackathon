package com.platform.user.internal;

import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** A person within an organization. Email is unique (case-insensitive) across the platform. */
@Entity
@Table(name = "app_user")
class AppUser extends TenantScopedEntity {

    enum Status {ACTIVE, DEACTIVATED}

    @Column(name = "email", nullable = false, length = 320)
    private String email;

    @Column(name = "display_name", nullable = false, length = 256)
    private String displayName;

    // Professional credentials — immutable once set (verified elsewhere); nullable.
    @Column(name = "ca_membership_no", length = 32)
    private String caMembershipNo;

    @Column(name = "cs_membership_no", length = 32)
    private String csMembershipNo;

    @Column(name = "din", length = 16)
    private String din;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private Status status = Status.ACTIVE;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected AppUser() {
    }

    AppUser(UUID organizationId, String email, String displayName,
            String caMembershipNo, String csMembershipNo, String din) {
        super(organizationId);
        this.email = email;
        this.displayName = displayName;
        this.caMembershipNo = caMembershipNo;
        this.csMembershipNo = csMembershipNo;
        this.din = din;
    }

    String getEmail() {
        return email;
    }

    String getDisplayName() {
        return displayName;
    }

    String getCaMembershipNo() {
        return caMembershipNo;
    }

    String getCsMembershipNo() {
        return csMembershipNo;
    }

    String getDin() {
        return din;
    }

    boolean isActive() {
        return status == Status.ACTIVE && deletedAt == null;
    }

    void deactivate() {
        this.status = Status.DEACTIVATED;
    }
}
