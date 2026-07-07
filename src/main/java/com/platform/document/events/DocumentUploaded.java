package com.platform.document.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a new source document is registered (state {@code RECEIVED}).
 * Downstream listeners: malware-scan coordinator, ingestion dashboard.
 */
public record DocumentUploaded(
        UUID documentId,
        UUID organizationId,
        UUID filingId,
        String sha256,
        String sourceChannel,
        String originalFilename) implements DomainEvent {

    @Override
    public String eventType() {
        return "document.uploaded";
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
