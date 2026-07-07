package com.platform.capitalstructure.internal;

import com.platform.capitalstructure.api.CapTableSnapshotDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "cap_table_snapshot")
class CapTableSnapshot extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "total_shares", nullable = false)
    private long totalShares;

    @Column(name = "paid_up_capital", nullable = false, precision = 20, scale = 2)
    private BigDecimal paidUpCapital;

    @Column(name = "holdings_json", nullable = false, columnDefinition = "jsonb")
    private String holdingsJson;

    @Column(name = "promoter_holding_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal promoterHoldingPercentage;

    protected CapTableSnapshot() {
        // JPA
    }

    CapTableSnapshot(UUID organizationId, UUID filingId, LocalDate snapshotDate,
                     long totalShares, BigDecimal paidUpCapital, String holdingsJson,
                     BigDecimal promoterHoldingPercentage) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.snapshotDate = snapshotDate;
        this.totalShares = totalShares;
        this.paidUpCapital = paidUpCapital;
        this.holdingsJson = holdingsJson != null ? holdingsJson : "[]";
        this.promoterHoldingPercentage = promoterHoldingPercentage != null ? promoterHoldingPercentage : BigDecimal.ZERO;
    }

    UUID getFilingId() {
        return filingId;
    }

    LocalDate getSnapshotDate() {
        return snapshotDate;
    }

    long getTotalShares() {
        return totalShares;
    }

    BigDecimal getPaidUpCapital() {
        return paidUpCapital;
    }

    String getHoldingsJson() {
        return holdingsJson;
    }

    BigDecimal getPromoterHoldingPercentage() {
        return promoterHoldingPercentage;
    }

    CapTableSnapshotDto toDto() {
        return new CapTableSnapshotDto(
                getId(),
                getOrganizationId(),
                filingId,
                snapshotDate,
                totalShares,
                paidUpCapital,
                holdingsJson,
                promoterHoldingPercentage,
                getCreatedAt()
        );
    }
}
