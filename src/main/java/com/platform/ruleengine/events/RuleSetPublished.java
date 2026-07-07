package com.platform.ruleengine.events;

import com.platform.shared.event.DomainEvent;

import java.time.LocalDate;
import java.util.UUID;

public record RuleSetPublished(
        UUID ruleSetVersionId,
        String name,
        String exchangeScope,
        LocalDate effectiveDate) implements DomainEvent {

    @Override
    public String eventType() {
        return "rule.set_published";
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
