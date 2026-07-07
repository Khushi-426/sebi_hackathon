package com.platform.review.events;

import com.platform.shared.event.DomainEvent;
import java.util.UUID;

public record SectionApproved(
        UUID draftSectionId,
        UUID organizationId,
        UUID filingId,
        UUID sectionVersionId,
        String contentHash,
        String approvedRole
) implements DomainEvent {
    @Override
    public String eventType() {
        return "review.section_approved";
    }
}
