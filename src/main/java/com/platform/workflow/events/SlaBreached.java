package com.platform.workflow.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/** A state's SLA elapsed without progress; lands in the unified exception queue (§10.2). */
public record SlaBreached(
        UUID instanceId,
        UUID organizationId,
        UUID filingId,
        String definitionName,
        String state,
        String severity) implements DomainEvent {

    @Override
    public String eventType() {
        return "workflow.sla_breached";
    }
}
