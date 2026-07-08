package com.platform.notification.api;

import java.time.Instant;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        UUID organizationId,
        UUID recipientId,
        UUID filingId,
        String category,
        String title,
        String body,
        boolean read,
        Instant createdAt) {
}
