package com.platform.consistency.internal;

import com.platform.consistency.api.ConsistencyCheckDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "consistency_check")
public class ConsistencyCheck extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "check_code", nullable = false, length = 64)
    private String checkCode;

    @Column(name = "source_a_fact_id")
    private UUID sourceAFactId;

    @Column(name = "source_a_value", length = 512)
    private String sourceAValue;

    @Column(name = "source_b_ref", length = 512)
    private String sourceBRef;

    @Column(name = "source_b_value", length = 512)
    private String sourceBValue;

    @Column(name = "delta_value", precision = 20, scale = 2)
    private BigDecimal deltaValue;

    @Column(name = "delta_percentage", precision = 10, scale = 4)
    private BigDecimal deltaPercentage;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "RAISED";

    @Column(name = "explanation", columnDefinition = "text")
    private String explanation;

    @Column(name = "resolved_by")
    private UUID resolvedBy;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected ConsistencyCheck() {
        // JPA
    }

    public ConsistencyCheck(UUID organizationId, UUID filingId, String checkCode, UUID sourceAFactId,
                            String sourceAValue, String sourceBRef, String sourceBValue,
                            BigDecimal deltaValue, BigDecimal deltaPercentage) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.checkCode = checkCode;
        this.sourceAFactId = sourceAFactId;
        this.sourceAValue = sourceAValue;
        this.sourceBRef = sourceBRef;
        this.sourceBValue = sourceBValue;
        this.deltaValue = deltaValue;
        this.deltaPercentage = deltaPercentage;
        this.status = "RAISED";
    }

    public ConsistencyCheckDto toDto() {
        return new ConsistencyCheckDto(
                getId(),
                getOrganizationId(),
                filingId,
                checkCode,
                sourceAFactId,
                sourceAValue,
                sourceBRef,
                sourceBValue,
                deltaValue,
                deltaPercentage,
                status,
                explanation,
                resolvedBy,
                resolvedAt,
                getCreatedAt(),
                getUpdatedAt()
        );
    }

    public void resolve(String explanation, UUID resolvedBy) {
        if (explanation == null || explanation.trim().isEmpty()) {
            throw new IllegalArgumentException("An explanation is mandatory to resolve a consistency flag.");
        }
        this.status = "RESOLVED";
        this.explanation = explanation.trim();
        this.resolvedBy = resolvedBy;
        this.resolvedAt = Instant.now();
    }

    public void dismiss(String reason, UUID dismissedBy) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A justification reason is mandatory to dismiss a consistency flag.");
        }
        this.status = "DISMISSED";
        this.explanation = reason.trim();
        this.resolvedBy = dismissedBy;
        this.resolvedAt = Instant.now();
    }

    public void softDelete() {
        this.deletedAt = Instant.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public UUID getFilingId() {
        return filingId;
    }

    public String getCheckCode() {
        return checkCode;
    }

    public UUID getSourceAFactId() {
        return sourceAFactId;
    }

    public String getSourceAValue() {
        return sourceAValue;
    }

    public String getSourceBRef() {
        return sourceBRef;
    }

    public String getSourceBValue() {
        return sourceBValue;
    }

    public BigDecimal getDeltaValue() {
        return deltaValue;
    }

    public BigDecimal getDeltaPercentage() {
        return deltaPercentage;
    }

    public String getStatus() {
        return status;
    }

    public String getExplanation() {
        return explanation;
    }

    public UUID getResolvedBy() {
        return resolvedBy;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }
}
