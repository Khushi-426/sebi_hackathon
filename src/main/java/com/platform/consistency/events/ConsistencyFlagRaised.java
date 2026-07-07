package com.platform.consistency.events;

import com.platform.shared.event.DomainEvent;

import java.math.BigDecimal;
import java.util.UUID;

public record ConsistencyFlagRaised(
        UUID checkId,
        UUID organizationId,
        UUID filingId,
        String checkCode,
        String sourceAValue,
        String sourceBValue,
        BigDecimal deltaValue,
        String severity
) implements DomainEvent {

    @Override
    public String eventType() {
        return "consistency.flag.raised";
    }
}
