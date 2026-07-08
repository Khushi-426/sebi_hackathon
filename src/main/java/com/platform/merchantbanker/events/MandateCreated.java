package com.platform.merchantbanker.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record MandateCreated(
        UUID mandateId,
        UUID merchantBankerFirmId,
        UUID issuerId,
        UUID filingId,
        String role) implements DomainEvent {

    @Override
    public String eventType() {
        return "merchantbanker.mandate_created";
    }

    @Override
    public UUID organizationId() {
        return null;
    }
}
