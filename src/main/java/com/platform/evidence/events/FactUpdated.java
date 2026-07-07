package com.platform.evidence.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a fact's value is mutated (not just its verification status). The
 * consistency engine re-evaluates all facts sharing the same logical identity.
 */
public record FactUpdated(
        UUID factId,
        UUID organizationId,
        UUID filingId,
        String entityType,
        String fieldName,
        String cause) implements DomainEvent {

    @Override
    public String eventType() {
        return "fact.updated";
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
