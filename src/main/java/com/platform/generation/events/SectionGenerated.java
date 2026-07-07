package com.platform.generation.events;

import com.platform.shared.event.DomainEvent;

import java.util.List;
import java.util.UUID;

public record SectionGenerated(
        UUID draftSectionId,
        UUID organizationId,
        UUID filingId,
        String sectionCode,
        UUID sectionVersionId,
        List<UUID> evidenceFactIds,
        boolean hasUnverifiedPlaceholders
) implements DomainEvent {

    @Override
    public String eventType() {
        return "section.generated";
    }
}
