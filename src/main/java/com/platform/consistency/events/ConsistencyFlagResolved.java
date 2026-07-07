package com.platform.consistency.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record ConsistencyFlagResolved(
        UUID checkId,
        UUID organizationId,
        UUID filingId,
        String checkCode,
        String resolutionStatus,
        String explanation,
        UUID resolvedBy
) implements DomainEvent {

    @Override
    public String eventType() {
        return "consistency.flag.resolved";
    }
}
