package com.platform.document.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a document is quarantined (e.g. malware detected, policy violation).
 * Downstream listeners: compliance dashboard, incident management.
 */
public record DocumentQuarantined(
        UUID documentId,
        UUID organizationId,
        UUID filingId,
        String reason) implements DomainEvent {

    @Override
    public String eventType() {
        return "document.quarantined";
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
