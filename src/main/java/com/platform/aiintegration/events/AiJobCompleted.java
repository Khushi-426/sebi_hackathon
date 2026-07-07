package com.platform.aiintegration.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when an AI job completes successfully and its result payload has been persisted.
 */
public record AiJobCompleted(
        UUID jobId,
        UUID organizationId,
        UUID filingId,
        String jobType,
        UUID sourceDocumentId
) implements DomainEvent {

    @Override
    public String eventType() {
        return "ai.job.completed";
    }
}
