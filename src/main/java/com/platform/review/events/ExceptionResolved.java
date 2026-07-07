package com.platform.review.events;

import com.platform.shared.event.DomainEvent;
import java.util.UUID;

public record ExceptionResolved(
        UUID exceptionId,
        UUID organizationId,
        UUID filingId,
        String exceptionType,
        UUID referenceId
) implements DomainEvent {
    @Override
    public String eventType() {
        return "review.exception_resolved";
    }
}
