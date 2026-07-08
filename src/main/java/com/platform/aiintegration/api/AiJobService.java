package com.platform.aiintegration.api;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The single entry point for dispatching AI work and recording results (design 3.22).
 *
 * <p>Other modules call {@link #dispatch} to request classification, extraction, embedding,
 * or narration. They never import an LLM SDK or call Gemini directly — this boundary is
 * ArchUnit-enforced.
 */
public interface AiJobService {

    /** Create a job, persist it, and publish a message to the appropriate RabbitMQ work queue. */
    AiJobDto dispatch(DispatchJobCommand cmd);

    /** Record a successful model invocation and mark the job as completed. */
    void handleResult(UUID jobId, String resultPayload, String modelName, String modelVersion,
                      int inputTokens, int outputTokens, int latencyMs, long costMicrocents);

    /** Record a failed model invocation; retries or marks the job as dead-lettered. */
    void handleFailure(UUID jobId, String errorMessage, String modelName, int latencyMs);

    Optional<AiJobDto> findById(UUID jobId);

    /** Fetch jobs by source document ID. */
    List<AiJobDto> findByDocument(UUID sourceDocumentId);

    /** Polling endpoint for the Python worker to pull pending extraction jobs. */
    List<AiJobDto> getPendingJobs();

    // ── Command & DTO records ──────────────────────────────────────────────────

    /**
     * @param organizationId  owning tenant
     * @param filingId        engagement-scoped filing
     * @param jobType         the kind of AI work to perform
     * @param sourceDocumentId optional document this job operates on
     * @param promptVersionId  optional locked prompt version; resolved automatically if null
     * @param parameters       free-form parameters forwarded to the worker
     */
    record DispatchJobCommand(
            UUID organizationId,
            UUID filingId,
            JobType jobType,
            UUID sourceDocumentId,
            UUID promptVersionId,
            Map<String, Object> parameters
    ) {
    }

    record AiJobDto(
            UUID id,
            UUID organizationId,
            UUID filingId,
            JobType jobType,
            UUID sourceDocumentId,
            UUID promptVersionId,
            String status,
            java.time.Instant dispatchedAt,
            java.time.Instant completedAt,
            String errorMessage,
            int retryCount,
            String resultPayload
    ) {
    }

    enum JobType {
        CLASSIFY,
        EXTRACT,
        EMBED,
        NARRATE,
        CLAIM_EXTRACT
    }
}
