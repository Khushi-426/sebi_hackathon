package com.platform.generation.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record SectionStale(
        UUID draftSectionId,
        UUID organizationId,
        UUID filingId,
        String sectionCode,
        UUID currentSectionVersionId,
        UUID staleFactId,
        String reason
) implements DomainEvent {

    @Override
    public String eventType() {
        return "section.stale";
    }
}
