package com.platform.capitalstructure.events;

import com.platform.shared.event.DomainEvent;

import java.time.LocalDate;
import java.util.UUID;

public record CapTableGapDetected(
        UUID organizationId,
        UUID filingId,
        LocalDate fromDate,
        LocalDate toDate,
        String errorMessage) implements DomainEvent {

    @Override
    public String eventType() {
        return "capital_structure.gap_detected";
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
