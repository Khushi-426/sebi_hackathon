package com.platform.evidence.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a user confirms an extracted fact, advancing the verification status
 * from EXTRACTED to USER_CONFIRMED.
 */
public record FactConfirmed(
        UUID factId,
        UUID organizationId,
        UUID filingId,
        String entityType,
        String fieldName,
        UUID confirmedBy) implements DomainEvent {

    @Override
    public String eventType() {
        return "fact.confirmed";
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
