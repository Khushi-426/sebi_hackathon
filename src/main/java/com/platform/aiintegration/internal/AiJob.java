package com.platform.aiintegration.internal;

import com.platform.aiintegration.api.AiJobService.AiJobDto;
import com.platform.aiintegration.api.AiJobService.JobType;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Tracks a single AI work unit from dispatch through completion or failure.
 *
 * <p>Extends {@link TenantScopedEntity} so every job is tenant-scoped and benefits from
 * RLS isolation and optimistic locking.
 */
@Entity
@Table(name = "ai_job")
class AiJob extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false, updatable = false)
    private UUID filingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", nullable = false, updatable = false, length = 32)
    private JobType jobType;

    @Column(name = "source_document_id", updatable = false)
    private UUID sourceDocumentId;

    @Column(name = "prompt_version_id", updatable = false)
    private UUID promptVersionId;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "dispatched_at", nullable = false)
    private Instant dispatchedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", length = 2048)
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;

    @Column(name = "result_payload", columnDefinition = "jsonb")
    private String resultPayload;

    protected AiJob() {
    }

    AiJob(UUID organizationId, UUID filingId, JobType jobType,
          UUID sourceDocumentId, UUID promptVersionId) {
        super(organizationId);
        this.filingId = filingId;
        this.jobType = jobType;
        this.sourceDocumentId = sourceDocumentId;
        this.promptVersionId = promptVersionId;
        this.status = "DISPATCHED";
        this.dispatchedAt = Instant.now();
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    UUID getFilingId() {
        return filingId;
    }

    JobType getJobType() {
        return jobType;
    }

    UUID getSourceDocumentId() {
        return sourceDocumentId;
    }

    UUID getPromptVersionId() {
        return promptVersionId;
    }

    String getStatus() {
        return status;
    }

    Instant getDispatchedAt() {
        return dispatchedAt;
    }

    Instant getCompletedAt() {
        return completedAt;
    }

    String getErrorMessage() {
        return errorMessage;
    }

    int getRetryCount() {
        return retryCount;
    }

    String getResultPayload() {
        return resultPayload;
    }

    // ── Mutators ───────────────────────────────────────────────────────────────

    void markCompleted(String resultPayload) {
        this.status = "COMPLETED";
        this.completedAt = Instant.now();
        this.resultPayload = resultPayload;
    }

    void markFailed(String errorMessage) {
        this.status = "FAILED";
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;
    }

    void markDeadLettered(String errorMessage) {
        this.status = "DLQ";
        this.completedAt = Instant.now();
        this.errorMessage = errorMessage;
    }

    void incrementRetryCount() {
        this.retryCount++;
    }

    // ── DTO projection ─────────────────────────────────────────────────────────

    AiJobDto toDto() {
        return new AiJobDto(
                getId(), getOrganizationId(), filingId, jobType, sourceDocumentId,
                promptVersionId, status, dispatchedAt, completedAt, errorMessage,
                retryCount, resultPayload
        );
    }
}
