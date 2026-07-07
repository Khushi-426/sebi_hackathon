package com.platform.evidence.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a fact is invalidated (terminal state). The full value history is
 * preserved for audit and compliance, but the fact no longer participates in draft
 * population or rule evaluation.
 */
public record FactInvalidated(
        UUID factId,
        UUID organizationId,
        UUID filingId,
        String entityType,
        String fieldName,
        String cause) implements DomainEvent {

    @Override
    public String eventType() {
        return "fact.invalidated";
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
