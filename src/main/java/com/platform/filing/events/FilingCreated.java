package com.platform.filing.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record FilingCreated(
        UUID filingId,
        UUID organizationId,
        UUID issuerId,
        UUID merchantBankerFirmId,
        String exchange,
        UUID ruleSetVersionId) implements DomainEvent {

    @Override
    public String eventType() {
        return "filing.created";
    }
}
