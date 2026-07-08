package com.platform.notification.internal;

import com.platform.notification.api.NotificationService;
import com.platform.registry.events.ConsentExpiring;
import com.platform.review.events.ExceptionResolved;
import com.platform.workflow.events.SlaBreached;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Turns workflow-relevant domain events into filing-broadcast notifications (§3.18). Content is
 * template-assembled from event fields — never free-form LLM text.
 */
@Component
class NotificationEventListener {

    private final NotificationService notificationService;

    NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @EventListener
    void on(SlaBreached event) {
        notificationService.notify(event.organizationId(), null, event.filingId(), "SLA_BREACH",
                "SLA breached: " + event.definitionName() + " @ " + event.state(),
                "The " + event.state() + " step exceeded its " + event.severity() + " SLA and needs attention.");
    }

    @EventListener
    void on(ExceptionResolved event) {
        notificationService.notify(event.organizationId(), null, event.filingId(), "EXCEPTION_RESOLVED",
                "Exception resolved: " + event.exceptionType(),
                "An exception of type " + event.exceptionType() + " was resolved.");
    }

    @EventListener
    void on(ConsentExpiring event) {
        notificationService.notify(event.organizationId(), null, event.filingId(), "CONSENT_EXPIRING",
                "Consent expiring soon",
                "A data-access consent is expiring and must be renewed to continue registry pulls.");
    }
}
