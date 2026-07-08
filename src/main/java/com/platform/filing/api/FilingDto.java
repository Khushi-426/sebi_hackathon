package com.platform.filing.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record FilingDto(
        UUID id,
        UUID organizationId,
        UUID issuerId,
        UUID merchantBankerFirmId,
        Exchange exchange,
        String projectName,
        LocalDate startDate,
        FilingStatus status,
        UUID ruleSetVersionId,
        Instant createdAt,
        Instant updatedAt) {
}
