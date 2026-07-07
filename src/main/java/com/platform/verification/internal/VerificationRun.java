package com.platform.verification.internal;

import com.platform.shared.domain.TenantScopedEntity;
import com.platform.verification.api.VerificationRunDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "verification_run")
public class VerificationRun extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "section_version_id", nullable = false)
    private UUID sectionVersionId;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "RUNNING";

    @Column(name = "total_claims", nullable = false)
    private int totalClaims = 0;

    @Column(name = "passed_claims", nullable = false)
    private int passedClaims = 0;

    @Column(name = "failed_claims", nullable = false)
    private int failedClaims = 0;

    @Column(name = "executed_at", nullable = false)
    private Instant executedAt;

    @Column(name = "execution_time_ms", nullable = false)
    private long executionTimeMs = 0;

    protected VerificationRun() {
        // JPA
    }

    public VerificationRun(UUID organizationId, UUID filingId, UUID sectionVersionId) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.sectionVersionId = sectionVersionId;
        this.status = "RUNNING";
        this.executedAt = Instant.now();
    }

    public VerificationRunDto toDto() {
        return new VerificationRunDto(
                getId(),
                getOrganizationId(),
                filingId,
                sectionVersionId,
                status,
                totalClaims,
                passedClaims,
                failedClaims,
                executedAt,
                executionTimeMs,
                getCreatedAt(),
                getUpdatedAt()
        );
    }

    public void complete(int totalClaims, int passedClaims, int failedClaims, long executionTimeMs) {
        this.totalClaims = totalClaims;
        this.passedClaims = passedClaims;
        this.failedClaims = failedClaims;
        this.executionTimeMs = executionTimeMs;
        this.status = (failedClaims > 0) ? "FAILED" : "PASSED";
        this.executedAt = Instant.now();
    }

    public void markError(String reason) {
        this.status = "ERROR";
        this.executedAt = Instant.now();
    }

    public UUID getFilingId() {
        return filingId;
    }

    public UUID getSectionVersionId() {
        return sectionVersionId;
    }

    public String getStatus() {
        return status;
    }

    public int getTotalClaims() {
        return totalClaims;
    }

    public int getPassedClaims() {
        return passedClaims;
    }

    public int getFailedClaims() {
        return failedClaims;
    }

    public Instant getExecutedAt() {
        return executedAt;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }
}
