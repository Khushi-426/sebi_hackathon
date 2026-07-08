package com.platform.filing.api;

import java.time.Instant;
import java.util.UUID;

public record FilingStatusHistoryDto(
        UUID id,
        UUID filingId,
        FilingStatus fromStatus,
        FilingStatus toStatus,
        UUID actorId,
        String reason,
        Instant occurredAt) {
}
