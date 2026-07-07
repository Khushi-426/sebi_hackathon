package com.platform.user.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record UserCreated(UUID userId, UUID organizationId, String email) implements DomainEvent {

    @Override
    public String eventType() {
        return "user.created";
    }

    @Override
    public UUID filingId() {
        return null;
    }
}
