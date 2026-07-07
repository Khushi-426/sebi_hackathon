package com.platform.document.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public contract for the Document module (design 3.7).
 *
 * <p>Every document follows the lifecycle:
 * {@code RECEIVED → SCANNED → CLASSIFIED → EXTRACTING → EXTRACTED}. Side-rails
 * {@code FAILED} and {@code QUARANTINED} can be entered from any state except
 * {@code EXTRACTED}.
 *
 * <p>All mutating operations publish domain events consumed by the extraction,
 * AI-orchestration, and compliance modules.
 */
public interface DocumentService {

    /**
     * Register a new document upload. Creates the entity in {@code RECEIVED} state and
     * publishes {@link com.platform.document.events.DocumentUploaded}.
     *
     * @throws IllegalArgumentException if a document with the same {@code sha256} already
     *                                  exists for this filing (deduplication)
     */
    SourceDocumentDto upload(UUID organizationId, UUID filingId, String originalFilename,
                             String s3Key, String sha256, String sourceChannel);

    /** Transition {@code RECEIVED → SCANNED} after malware scanning passes. */
    void markScanned(UUID documentId);

    /**
     * Transition {@code SCANNED → CLASSIFIED}. Publishes
     * {@link com.platform.document.events.DocumentClassified}.
     */
    void classify(UUID documentId, String docType, double confidence);

    /** Transition {@code CLASSIFIED → EXTRACTING}. */
    void markExtracting(UUID documentId);

    /** Transition {@code EXTRACTING → EXTRACTED} and record the page count. */
    void markExtracted(UUID documentId, int pageCount);

    /** Transition to {@code FAILED} from any non-terminal state. */
    void markFailed(UUID documentId, String reason);

    /**
     * Quarantine a document. Publishes
     * {@link com.platform.document.events.DocumentQuarantined}.
     */
    void quarantine(UUID documentId, String reason);

    /** Find a document by its id, excluding soft-deleted rows. */
    Optional<SourceDocumentDto> findById(UUID documentId);

    /** Find all non-deleted documents belonging to a filing. */
    List<SourceDocumentDto> findByFiling(UUID filingId);

    /**
     * Check whether a document with the given SHA-256 already exists for this filing
     * (excluding soft-deleted rows).
     */
    boolean isDuplicate(UUID filingId, String sha256);
}
