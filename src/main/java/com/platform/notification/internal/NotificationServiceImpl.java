package com.platform.notification.internal;

import com.platform.notification.api.NotificationDto;
import com.platform.notification.api.NotificationService;
import com.platform.notification.events.NotificationDelivered;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final DeliveryAttemptRepository deliveryRepository;
    private final ApplicationEventPublisher eventPublisher;

    NotificationServiceImpl(NotificationRepository notificationRepository,
                            NotificationPreferenceRepository preferenceRepository,
                            DeliveryAttemptRepository deliveryRepository,
                            ApplicationEventPublisher eventPublisher) {
        this.notificationRepository = notificationRepository;
        this.preferenceRepository = preferenceRepository;
        this.deliveryRepository = deliveryRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public NotificationDto notify(UUID organizationId, UUID recipientId, UUID filingId,
                                  String category, String title, String body) {
        Notification notification = new Notification(organizationId, recipientId, filingId, category, title, body);
        notification = notificationRepository.save(notification);

        // Channel selection: in-app is always recorded; email only if the recipient opted in.
        boolean email = recipientId != null && preferenceRepository
                .findByUserIdAndCategory(recipientId, category)
                .map(NotificationPreference::isEmail)
                .orElse(false);

        deliveryRepository.save(new DeliveryAttempt(notification.getId(), "IN_APP", "DELIVERED", null));
        eventPublisher.publishEvent(new NotificationDelivered(notification.getId(), organizationId,
                recipientId, filingId, "IN_APP"));
        if (email) {
            deliveryRepository.save(new DeliveryAttempt(notification.getId(), "EMAIL", "QUEUED", null));
        }
        return notification.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> forRecipient(UUID recipientId, boolean unreadOnly) {
        List<Notification> list = unreadOnly
                ? notificationRepository.findByRecipientIdAndReadOrderByCreatedAtDesc(recipientId, false)
                : notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        return list.stream().map(Notification::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> forFiling(UUID filingId) {
        return notificationRepository.findByFilingIdOrderByCreatedAtDesc(filingId).stream()
                .map(Notification::toDto).collect(Collectors.toList());
    }

    @Override
    public void markRead(UUID notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.markRead();
            notificationRepository.save(n);
        });
    }

    @Override
    public void setPreference(UUID userId, String category, boolean inApp, boolean email) {
        NotificationPreference pref = preferenceRepository.findByUserIdAndCategory(userId, category)
                .orElseGet(() -> new NotificationPreference(userId, category, inApp, email));
        pref.update(inApp, email);
        preferenceRepository.save(pref);
    }
}
