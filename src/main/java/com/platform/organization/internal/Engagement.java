package com.platform.organization.internal;

import com.platform.organization.api.EngagementScope;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * The cross-tenant bridge (mb_org, issuer_org, filing) with granted scopes. Granted scopes live
 * in {@code engagement_role_binding}. Revocation is a timestamp, not a delete, so the audit
 * chain never dangles.
 */
@Entity
@Table(name = "engagement")
class Engagement extends BaseEntity {

    @Column(name = "merchant_banker_org_id", nullable = false, updatable = false)
    private UUID merchantBankerOrgId;

    @Column(name = "issuer_org_id", nullable = false, updatable = false)
    private UUID issuerOrgId;

    @Column(name = "filing_id", updatable = false)
    private UUID filingId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "engagement_role_binding",
            joinColumns = @JoinColumn(name = "engagement_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "scope", nullable = false, length = 32)
    private Set<EngagementScope> scopes = EnumSet.noneOf(EngagementScope.class);

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected Engagement() {
    }

    Engagement(UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId, Set<EngagementScope> scopes) {
        this.merchantBankerOrgId = merchantBankerOrgId;
        this.issuerOrgId = issuerOrgId;
        this.filingId = filingId;
        this.scopes = scopes.isEmpty() ? EnumSet.noneOf(EngagementScope.class) : EnumSet.copyOf(scopes);
    }

    UUID getMerchantBankerOrgId() {
        return merchantBankerOrgId;
    }

    UUID getIssuerOrgId() {
        return issuerOrgId;
    }

    UUID getFilingId() {
        return filingId;
    }

    Set<EngagementScope> getScopes() {
        return scopes.isEmpty() ? EnumSet.noneOf(EngagementScope.class) : EnumSet.copyOf(scopes);
    }

    boolean isRevoked() {
        return revokedAt != null;
    }

    void revoke(Instant when) {
        if (revokedAt == null) {
            this.revokedAt = when;
        }
    }
}
