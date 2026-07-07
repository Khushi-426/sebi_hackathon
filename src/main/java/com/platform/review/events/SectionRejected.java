package com.platform.review.events;

import com.platform.shared.event.DomainEvent;
import java.util.UUID;

public record SectionRejected(
        UUID draftSectionId,
        UUID organizationId,
        UUID filingId,
        UUID sectionVersionId,
        String reason
) implements DomainEvent {
    @Override
    public String eventType() {
        return "review.section_rejected";
    }
}
