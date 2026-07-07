package com.platform.extraction.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public contract for the extraction module (design 3.8, 8). Other modules interact with
 * extraction only through this interface — the {@code internal} package is sealed.
 *
 * <p>The service orchestrates the lifecycle of extraction jobs: schema look-up, job dispatch,
 * result validation with confidence gating, and correction capture for feedback loops.
 */
public interface ExtractionService {

    /**
     * Create a new extraction job for the given document and dispatch it to the extraction
     * pipeline via RabbitMQ.
     *
     * @param organizationId   owning tenant
     * @param filingId         engagement filing
     * @param sourceDocumentId the source document to extract from
     * @param docType          document type used to select the active extraction schema
     * @return the newly created job DTO
     * @throws IllegalStateException if no active schema exists for the given doc type
     */
    ExtractionJobDto startExtraction(UUID organizationId, UUID filingId,
                                     UUID sourceDocumentId, String docType);

    /**
     * Process a successful extraction result from the pipeline. Validates the payload against
     * the field schema, gates each field by its confidence threshold, and publishes
     * {@code FactCandidateProduced} events for every extracted field.
     *
     * @param jobId         the extraction job that completed
     * @param resultPayload raw JSON result payload from the extraction worker
     * @throws IllegalArgumentException if the job does not exist
     */
    void completeExtraction(UUID jobId, String resultPayload);

    /**
     * Record that an extraction attempt failed. Increments the retry counter; if the retry
     * limit (design §8.4) is not yet reached the job is re-queued as PENDING, otherwise it
     * transitions to FAILED and an {@code ExtractionFailed} event is published.
     *
     * @param jobId        the extraction job that failed
     * @param errorMessage human-readable error detail
     * @throws IllegalArgumentException if the job does not exist
     */
    void failExtraction(UUID jobId, String errorMessage);

    /**
     * Capture a human correction to an extracted field value — used by the confirmation UI
     * and fed back into the extraction feedback loop (design §8.2).
     *
     * @param organizationId owning tenant
     * @param jobId          the extraction job that produced the original value
     * @param fieldName      the field being corrected
     * @param originalValue  original extracted value (stored as JSON)
     * @param correctedValue corrected value (stored as JSON)
     * @param correctedBy    the user who made the correction
     * @param docType        document type for this field
     * @param schemaVersion  extraction schema version at correction time
     */
    void recordCorrection(UUID organizationId, UUID jobId, String fieldName,
                          Object originalValue, Object correctedValue, UUID correctedBy,
                          String docType, int schemaVersion);

    /**
     * Look up a single extraction job by id.
     */
    Optional<ExtractionJobDto> findById(UUID jobId);

    /**
     * Find all extraction jobs associated with a given source document.
     */
    List<ExtractionJobDto> findByDocument(UUID sourceDocumentId);
}
