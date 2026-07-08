package com.platform.notification.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(UUID recipientId);
    List<Notification> findByRecipientIdAndReadOrderByCreatedAtDesc(UUID recipientId, boolean read);
    List<Notification> findByFilingIdOrderByCreatedAtDesc(UUID filingId);
}

interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, UUID> {
    Optional<NotificationPreference> findByUserIdAndCategory(UUID userId, String category);
}

interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, UUID> {
}
