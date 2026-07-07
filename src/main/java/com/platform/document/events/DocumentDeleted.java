package com.platform.document.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a document is soft-deleted.
 * Downstream listeners: extraction cleanup, S3 retention policy evaluator.
 */
public record DocumentDeleted(
        UUID documentId,
        UUID organizationId,
        UUID filingId) implements DomainEvent {

    @Override
    public String eventType() {
        return "document.deleted";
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
