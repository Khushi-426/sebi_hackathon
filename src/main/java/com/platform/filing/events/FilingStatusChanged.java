package com.platform.filing.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record FilingStatusChanged(
        UUID filingId,
        UUID organizationId,
        String fromStatus,
        String toStatus,
        UUID actorId) implements DomainEvent {

    @Override
    public String eventType() {
        return "filing.status_changed";
    }
}
