package com.platform.registry.events;

import com.platform.shared.event.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ConsentExpiring(
        UUID consentId,
        UUID organizationId,
        UUID issuerId,
        String scope,
        Instant expiresAt) implements DomainEvent {

    @Override
    public String eventType() {
        return "consent.expiring";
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
