package com.platform.document.internal;

import com.platform.document.api.SourceDocumentDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * A single source artifact (PDF, spreadsheet, image, etc.) uploaded to or pulled into the
 * platform for a filing. Each document follows a linear lifecycle:
 * {@code RECEIVED → SCANNED → CLASSIFIED → EXTRACTING → EXTRACTED},
 * with side-rails {@code FAILED} and {@code QUARANTINED}.
 *
 * <p>Deduplication is enforced per filing via a unique partial index on
 * {@code (filing_id, sha256) where deleted_at is null}.
 */
@Entity
@Table(name = "source_document")
class SourceDocument extends TenantScopedEntity {

    static final String STATUS_RECEIVED = "RECEIVED";
    static final String STATUS_SCANNED = "SCANNED";
    static final String STATUS_CLASSIFIED = "CLASSIFIED";
    static final String STATUS_EXTRACTING = "EXTRACTING";
    static final String STATUS_EXTRACTED = "EXTRACTED";
    static final String STATUS_FAILED = "FAILED";
    static final String STATUS_QUARANTINED = "QUARANTINED";

    /** Terminal states: no further transitions allowed out of these. */
    private static final Set<String> TERMINAL_STATES = Set.of(STATUS_EXTRACTED, STATUS_QUARANTINED);

    @Column(name = "filing_id", nullable = false, updatable = false)
    private UUID filingId;

    @Column(name = "original_filename", nullable = false, length = 512)
    private String originalFilename;

    @Column(name = "doc_type", length = 64)
    private String docType;

    @Column(name = "source_channel", nullable = false, length = 32)
    private String sourceChannel;

    @Column(name = "s3_key", nullable = false, length = 1024)
    private String s3Key;

    @Column(name = "sha256", nullable = false, length = 64)
    private String sha256;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(name = "classification_confidence", precision = 4, scale = 3)
    private BigDecimal classificationConfidence;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "quarantine_reason", length = 512)
    private String quarantineReason;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected SourceDocument() {
    }

    SourceDocument(UUID organizationId, UUID filingId, String originalFilename,
                   String s3Key, String sha256, String sourceChannel) {
        super(organizationId);
        this.filingId = filingId;
        this.originalFilename = originalFilename;
        this.s3Key = s3Key;
        this.sha256 = sha256;
        this.sourceChannel = sourceChannel;
        this.status = STATUS_RECEIVED;
    }

    // ---- Getters ----

    UUID getFilingId() {
        return filingId;
    }

    String getOriginalFilename() {
        return originalFilename;
    }

    String getDocType() {
        return docType;
    }

    String getSourceChannel() {
        return sourceChannel;
    }

    String getS3Key() {
        return s3Key;
    }

    String getSha256() {
        return sha256;
    }

    Integer getPageCount() {
        return pageCount;
    }

    BigDecimal getClassificationConfidence() {
        return classificationConfidence;
    }

    String getStatus() {
        return status;
    }

    String getQuarantineReason() {
        return quarantineReason;
    }

    Instant getDeletedAt() {
        return deletedAt;
    }

    boolean isDeleted() {
        return deletedAt != null;
    }

    // ---- State transitions ----

    void transitionToScanned() {
        requireStatus(STATUS_RECEIVED, STATUS_SCANNED);
        this.status = STATUS_SCANNED;
    }

    void transitionToClassified(String docType, double confidence) {
        requireStatus(STATUS_SCANNED, STATUS_CLASSIFIED);
        this.docType = docType;
        this.classificationConfidence = BigDecimal.valueOf(confidence);
        this.status = STATUS_CLASSIFIED;
    }

    void transitionToExtracting() {
        requireStatus(STATUS_CLASSIFIED, STATUS_EXTRACTING);
        this.status = STATUS_EXTRACTING;
    }

    void transitionToExtracted(int pageCount) {
        requireStatus(STATUS_EXTRACTING, STATUS_EXTRACTED);
        this.pageCount = pageCount;
        this.status = STATUS_EXTRACTED;
    }

    void transitionToFailed(String reason) {
        requireNotTerminal(STATUS_FAILED);
        this.status = STATUS_FAILED;
        this.quarantineReason = reason;
    }

    void transitionToQuarantined(String reason) {
        requireNotTerminal(STATUS_QUARANTINED);
        this.status = STATUS_QUARANTINED;
        this.quarantineReason = reason;
    }

    void softDelete() {
        this.deletedAt = Instant.now();
    }

    // ---- Projection ----

    SourceDocumentDto toDto() {
        return new SourceDocumentDto(
                getId(),
                getOrganizationId(),
                filingId,
                originalFilename,
                docType,
                sourceChannel,
                s3Key,
                sha256,
                pageCount,
                classificationConfidence,
                status,
                quarantineReason,
                getCreatedAt());
    }

    // ---- Transition helpers ----

    private void requireStatus(String expected, String target) {
        if (!expected.equals(this.status)) {
            throw new IllegalStateException(
                    "Cannot transition to " + target + ": expected status " + expected
                            + " but was " + this.status + " (document " + getId() + ")");
        }
    }

    private void requireNotTerminal(String target) {
        if (TERMINAL_STATES.contains(this.status)) {
            throw new IllegalStateException(
                    "Cannot transition to " + target + " from terminal state " + this.status
                            + " (document " + getId() + ")");
        }
    }
}
