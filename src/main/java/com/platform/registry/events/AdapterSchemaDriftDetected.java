package com.platform.registry.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record AdapterSchemaDriftDetected(
        String adapterName,
        String errorDetail) implements DomainEvent {

    @Override
    public String eventType() {
        return "registry.adapter_schema_drift";
    }

    @Override
    public UUID filingId() {
        return null;
    }

    @Override
    public UUID organizationId() {
        return null;
    }
}
