package com.platform.notification.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record NotificationDelivered(
        UUID notificationId,
        UUID organizationId,
        UUID recipientId,
        UUID filingId,
        String channel) implements DomainEvent {

    @Override
    public String eventType() {
        return "notification.delivered";
    }
}
