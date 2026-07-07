package com.platform.document.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Read-only projection of a {@code source_document} row. Returned from every
 * {@link DocumentService} query method so that callers never depend on the internal JPA entity.
 *
 * @param id                      UUIDv7 primary key
 * @param organizationId          owning tenant
 * @param filingId                filing this document belongs to
 * @param originalFilename        name as uploaded by the user
 * @param docType                 classification label, {@code null} until classified
 * @param sourceChannel           how the document arrived (UPLOAD, MCA, GST, etc.)
 * @param s3Key                   S3 object key for the raw artifact
 * @param sha256                  content hash for deduplication
 * @param pageCount               number of pages, {@code null} until extraction completes
 * @param classificationConfidence model confidence in docType, {@code null} until classified
 * @param status                  lifecycle state (RECEIVED → SCANNED → CLASSIFIED → …)
 * @param quarantineReason        reason if status is QUARANTINED, otherwise {@code null}
 * @param createdAt               row creation timestamp
 */
public record SourceDocumentDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        String originalFilename,
        String docType,
        String sourceChannel,
        String s3Key,
        String sha256,
        Integer pageCount,
        BigDecimal classificationConfidence,
        String status,
        String quarantineReason,
        Instant createdAt) {
}
