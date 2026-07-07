package com.platform.extraction.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable projection of an extraction job for cross-module consumption. Carries only the
 * state visible to callers — no JPA entity internals leak past this boundary.
 *
 * @param id                  job primary key (UUIDv7)
 * @param organizationId      owning tenant
 * @param filingId            engagement filing this job belongs to
 * @param sourceDocumentId    the source document being extracted
 * @param extractionSchemaId  the schema used for this extraction
 * @param status              job lifecycle state (PENDING, IN_PROGRESS, COMPLETED, FAILED)
 * @param startedAt           when the extraction worker picked up the job, nullable
 * @param completedAt         when the extraction finished (success or failure), nullable
 * @param errorMessage        error detail if the job failed, nullable
 * @param retryCount          how many times this job has been retried
 */
public record ExtractionJobDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID sourceDocumentId,
        UUID extractionSchemaId,
        String status,
        Instant startedAt,
        Instant completedAt,
        String errorMessage,
        int retryCount) {
}
