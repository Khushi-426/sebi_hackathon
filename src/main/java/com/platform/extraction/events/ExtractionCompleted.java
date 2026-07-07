package com.platform.extraction.events;

import com.platform.shared.event.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when an extraction job completes successfully and all fact candidates have been
 * produced. Downstream modules (fact persistence, workflow) use this to trigger their own
 * processing.
 *
 * @param jobId          the completed extraction job
 * @param documentId     the source document that was extracted
 * @param organizationId owning tenant
 * @param filingId       engagement filing
 * @param docType        document type that was extracted
 * @param factCount      number of fact candidates produced from this extraction
 */
public record ExtractionCompleted(
        UUID jobId,
        UUID documentId,
        UUID organizationId,
        UUID filingId,
        String docType,
        int factCount) implements DomainEvent {

    private static final String EVENT_TYPE = "extraction.completed";

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }

    @Override
    public UUID filingId() {
        return filingId;
    }

    @Override
    public UUID organizationId() {
        return organizationId;
    }
}
