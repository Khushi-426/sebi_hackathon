package com.platform.export.events;

import com.platform.shared.event.DomainEvent;
import java.util.UUID;

public record ExportCompleted(
        UUID exportJobId,
        UUID organizationId,
        UUID filingId,
        String exportType,
        String artifactS3Key,
        String contentHash
) implements DomainEvent {
    @Override
    public String eventType() {
        return "export.completed";
    }
}
