package com.platform.extraction.events;

import com.platform.shared.event.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Published when an extraction job exhausts its retry budget and transitions to FAILED.
 * The workflow module uses this to surface the failure in the engagement dashboard and
 * optionally alert the assigned team member.
 *
 * @param jobId          the failed extraction job
 * @param documentId     the source document that failed extraction
 * @param organizationId owning tenant
 * @param filingId       engagement filing
 * @param docType        document type that was being extracted
 * @param errorMessage   human-readable error detail
 */
public record ExtractionFailed(
        UUID jobId,
        UUID documentId,
        UUID organizationId,
        UUID filingId,
        String docType,
        String errorMessage) implements DomainEvent {

    private static final String EVENT_TYPE = "extraction.failed";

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
