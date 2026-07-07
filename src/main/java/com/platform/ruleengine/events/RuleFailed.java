package com.platform.ruleengine.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record RuleFailed(
        UUID evaluationId,
        UUID organizationId,
        UUID filingId,
        UUID ruleId,
        String ruleCode,
        String severity,
        String failureReason) implements DomainEvent {

    @Override
    public String eventType() {
        return "rule.failed";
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
