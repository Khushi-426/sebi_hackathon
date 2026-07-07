package com.platform.registry.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record ConsentRevoked(
        UUID consentId,
        UUID organizationId,
        UUID issuerId,
        String scope,
        UUID revokedBy) implements DomainEvent {

    @Override
    public String eventType() {
        return "consent.revoked";
    }

    @Override
    public UUID filingId() {
        return null;
    }

    @Override
    public UUID organizationId() {
        return organizationId;
    }
}
