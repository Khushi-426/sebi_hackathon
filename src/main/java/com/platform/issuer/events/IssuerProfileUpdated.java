package com.platform.issuer.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/** Emitted on issuer master changes; the registry module schedules pulls off this (§3.4, §3.10). */
public record IssuerProfileUpdated(
        UUID issuerId,
        UUID organizationId,
        String cin) implements DomainEvent {

    @Override
    public String eventType() {
        return "issuer.profile_updated";
    }

    @Override
    public UUID filingId() {
        return null;
    }
}
