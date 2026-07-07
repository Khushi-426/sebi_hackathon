package com.platform.capitalstructure.events;

import com.platform.shared.event.DomainEvent;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CapTableRecomputed(
        UUID snapshotId,
        UUID organizationId,
        UUID filingId,
        LocalDate snapshotDate,
        long totalShares,
        BigDecimal paidUpCapital,
        BigDecimal promoterHoldingPercentage) implements DomainEvent {

    @Override
    public String eventType() {
        return "capital_structure.cap_table_recomputed";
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
