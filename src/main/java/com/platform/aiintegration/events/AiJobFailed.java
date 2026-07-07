package com.platform.aiintegration.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when an AI job fails permanently (retries exhausted or explicitly dead-lettered).
 */
public record AiJobFailed(
        UUID jobId,
        UUID organizationId,
        UUID filingId,
        String jobType,
        UUID sourceDocumentId,
        String errorMessage
) implements DomainEvent {

    @Override
    public String eventType() {
        return "ai.job.failed";
    }
}
