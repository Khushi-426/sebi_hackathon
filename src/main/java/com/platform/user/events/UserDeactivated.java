package com.platform.user.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/** Consumed by the auth module to revoke all of the user's sessions immediately (design 3.1). */
public record UserDeactivated(UUID userId, UUID organizationId) implements DomainEvent {

    @Override
    public String eventType() {
        return "user.deactivated";
    }

    @Override
    public UUID filingId() {
        return null;
    }
}
