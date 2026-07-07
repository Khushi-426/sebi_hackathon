package com.platform.extraction.internal;

import com.platform.extraction.api.ExtractionJobDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Tracks a single extraction run against a source document using a specific schema.
 * Lifecycle: PENDING → IN_PROGRESS → COMPLETED | FAILED. Failed jobs may cycle back to
 * PENDING up to {@code MAX_RETRIES} times before terminal failure (design §8.4).
 */
@Entity
@Table(name = "extraction_job")
class ExtractionJob extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false, updatable = false)
    private UUID filingId;

    @Column(name = "source_document_id", nullable = false, updatable = false)
    private UUID sourceDocumentId;

    @Column(name = "extraction_schema_id", nullable = false, updatable = false)
    private UUID extractionSchemaId;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", length = 2048)
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;

    @Column(name = "result_s3_key", length = 1024)
    private String resultS3Key;

    protected ExtractionJob() {
    }

    ExtractionJob(UUID organizationId, UUID filingId, UUID sourceDocumentId,
                  UUID extractionSchemaId) {
        super(organizationId);
        this.filingId = filingId;
        this.sourceDocumentId = sourceDocumentId;
        this.extractionSchemaId = extractionSchemaId;
        this.status = "PENDING";
    }

    // --- Accessors ---

    UUID getFilingId() {
        return filingId;
    }

    UUID getSourceDocumentId() {
        return sourceDocumentId;
    }

    UUID getExtractionSchemaId() {
        return extractionSchemaId;
    }

    String getStatus() {
        return status;
    }

    void setStatus(String status) {
        this.status = status;
    }

    Instant getStartedAt() {
        return startedAt;
    }

    void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    Instant getCompletedAt() {
        return completedAt;
    }

    void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    String getErrorMessage() {
        return errorMessage;
    }

    void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    int getRetryCount() {
        return retryCount;
    }

    void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    String getResultS3Key() {
        return resultS3Key;
    }

    void setResultS3Key(String resultS3Key) {
        this.resultS3Key = resultS3Key;
    }

    ExtractionJobDto toDto() {
        return new ExtractionJobDto(
                getId(),
                getOrganizationId(),
                filingId,
                sourceDocumentId,
                extractionSchemaId,
                status,
                startedAt,
                completedAt,
                errorMessage,
                retryCount);
    }
}
