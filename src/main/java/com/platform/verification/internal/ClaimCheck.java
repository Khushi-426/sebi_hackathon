package com.platform.verification.internal;

import com.platform.shared.domain.TenantScopedEntity;
import com.platform.verification.api.ClaimCheckDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "claim_check")
public class ClaimCheck extends TenantScopedEntity {

    @Column(name = "verification_run_id", nullable = false)
    private UUID verificationRunId;

    @Column(name = "claim_text", nullable = false, length = 1024)
    private String claimText;

    @Column(name = "claim_type", nullable = false, length = 32)
    private String claimType;

    @Column(name = "claimed_value", nullable = false, length = 256)
    private String claimedValue;

    @Column(name = "matched_fact_id")
    private UUID matchedFactId;

    @Column(name = "fact_value", length = 256)
    private String factValue;

    @Column(name = "normalization_applied", length = 128)
    private String normalizationApplied;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "failure_reason", length = 512)
    private String failureReason;

    protected ClaimCheck() {
        // JPA
    }

    public ClaimCheck(UUID organizationId, UUID verificationRunId, String claimText, String claimType,
                      String claimedValue, UUID matchedFactId, String factValue, String normalizationApplied,
                      String status, String failureReason) {
        setOrganizationId(organizationId);
        this.verificationRunId = verificationRunId;
        this.claimText = claimText;
        this.claimType = claimType;
        this.claimedValue = claimedValue;
        this.matchedFactId = matchedFactId;
        this.factValue = factValue;
        this.normalizationApplied = normalizationApplied;
        this.status = status;
        this.failureReason = failureReason;
    }

    public ClaimCheckDto toDto() {
        return new ClaimCheckDto(
                getId(),
                getOrganizationId(),
                verificationRunId,
                claimText,
                claimType,
                claimedValue,
                matchedFactId,
                factValue,
                normalizationApplied,
                status,
                failureReason,
                getCreatedAt(),
                getUpdatedAt()
        );
    }

    public UUID getVerificationRunId() {
        return verificationRunId;
    }

    public String getClaimText() {
        return claimText;
    }

    public String getClaimType() {
        return claimType;
    }

    public String getClaimedValue() {
        return claimedValue;
    }

    public UUID getMatchedFactId() {
        return matchedFactId;
    }

    public String getFactValue() {
        return factValue;
    }

    public String getNormalizationApplied() {
        return normalizationApplied;
    }

    public String getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
