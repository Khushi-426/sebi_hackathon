package com.platform.document.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when classification completes (state transitions to {@code CLASSIFIED}).
 * Downstream listeners: extraction-schema resolver, AI job scheduler.
 */
public record DocumentClassified(
        UUID documentId,
        UUID organizationId,
        UUID filingId,
        String docType,
        double confidence) implements DomainEvent {

    @Override
    public String eventType() {
        return "document.classified";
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
