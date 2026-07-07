package com.platform.capitalstructure.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CapTableSnapshotDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        LocalDate snapshotDate,
        long totalShares,
        BigDecimal paidUpCapital,
        String holdingsJson,
        BigDecimal promoterHoldingPercentage,
        Instant createdAt) {
}
