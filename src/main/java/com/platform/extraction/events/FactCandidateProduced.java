package com.platform.extraction.events;

import com.platform.shared.event.DomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Published for each individual field extracted from a document. Fact persistence listens to
 * these events to create {@code extracted_fact} rows; the human confirmation queue picks up
 * candidates whose confidence falls below the configured threshold.
 *
 * @param jobId        the extraction job that produced this candidate
 * @param documentId   the source document
 * @param organizationId owning tenant
 * @param filingId     engagement filing
 * @param entityType   the logical entity type (e.g. {@code "ISSUER"}, {@code "DIRECTOR"})
 * @param fieldName    the extracted field name (e.g. {@code "company_name"}, {@code "din"})
 * @param valueJson    the extracted value serialized as JSON
 * @param confidence   extraction confidence score (0.000–1.000)
 * @param pageNumber   source page number, nullable
 * @param boundingBox  page-normalized bounding box as JSON ({@code {x, y, w, h}}), nullable
 */
public record FactCandidateProduced(
        UUID jobId,
        UUID documentId,
        UUID organizationId,
        UUID filingId,
        String entityType,
        String fieldName,
        String valueJson,
        double confidence,
        Integer pageNumber,
        String boundingBox) implements DomainEvent {

    private static final String EVENT_TYPE = "extraction.fact_candidate_produced";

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
