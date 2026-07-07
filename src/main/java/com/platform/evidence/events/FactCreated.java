package com.platform.evidence.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a new fact is recorded from any source channel. The consistency engine
 * listens for this to trigger cross-source reconciliation of the same logical identity.
 */
public record FactCreated(
        UUID factId,
        UUID organizationId,
        UUID filingId,
        String entityType,
        String entityRef,
        String fieldName,
        String sourceChannel) implements DomainEvent {

    @Override
    public String eventType() {
        return "fact.created";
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
