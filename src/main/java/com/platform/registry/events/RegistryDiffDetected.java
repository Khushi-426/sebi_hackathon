package com.platform.registry.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record RegistryDiffDetected(
        UUID snapshotId,
        UUID organizationId,
        UUID filingId,
        UUID issuerId,
        String source,
        String diffJson) implements DomainEvent {

    @Override
    public String eventType() {
        return "registry.diff_detected";
    }

    @Override
    public UUID filingId() {
        return filingId;
    }

    @Override
    public UUID organizationId() {
        return organizationId;
    }
}
