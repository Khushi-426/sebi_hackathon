package com.platform.evidence.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when a CA/CS professional certifies a fact, advancing it to
 * PROFESSIONAL_CERTIFIED — the highest verification tier.
 */
public record FactCertified(
        UUID factId,
        UUID organizationId,
        UUID filingId,
        String entityType,
        String fieldName,
        UUID certifiedBy) implements DomainEvent {

    @Override
    public String eventType() {
        return "fact.certified";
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
