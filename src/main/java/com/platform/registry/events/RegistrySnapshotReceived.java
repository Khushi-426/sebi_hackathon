package com.platform.registry.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record RegistrySnapshotReceived(
        UUID snapshotId,
        UUID organizationId,
        UUID filingId,
        UUID issuerId,
        String source) implements DomainEvent {

    @Override
    public String eventType() {
        return "registry.snapshot_received";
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
