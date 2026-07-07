package com.platform.export.events;

import com.platform.shared.event.DomainEvent;
import java.util.UUID;

public record ExportFailed(
        UUID exportJobId,
        UUID organizationId,
        UUID filingId,
        String exportType,
        String errorMessage
) implements DomainEvent {
    @Override
    public String eventType() {
        return "export.failed";
    }
}
