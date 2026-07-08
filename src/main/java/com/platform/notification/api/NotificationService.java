package com.platform.notification.api;

import java.util.List;
import java.util.UUID;

public interface NotificationService {

    /** Create and deliver a notification through the recipient's enabled channels for this category. */
    NotificationDto notify(UUID organizationId, UUID recipientId, UUID filingId,
                           String category, String title, String body);

    List<NotificationDto> forRecipient(UUID recipientId, boolean unreadOnly);

    /** Filing-broadcast notifications (no specific recipient) — the portal's filing activity feed. */
    List<NotificationDto> forFiling(UUID filingId);

    void markRead(UUID notificationId);

    void setPreference(UUID userId, String category, boolean inApp, boolean email);
}
