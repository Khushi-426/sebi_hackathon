package com.platform.ruleengine.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record RuleEvaluationCompleted(
        UUID evaluationId,
        UUID organizationId,
        UUID filingId,
        UUID ruleId,
        String ruleCode,
        String status) implements DomainEvent {

    @Override
    public String eventType() {
        return "rule.evaluation_completed";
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
