package com.platform.workflow.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record WorkflowTransitioned(
        UUID instanceId,
        UUID organizationId,
        UUID filingId,
        String definitionName,
        String fromState,
        String toState,
        UUID actorId) implements DomainEvent {

    @Override
    public String eventType() {
        return "workflow.transitioned";
    }
}
