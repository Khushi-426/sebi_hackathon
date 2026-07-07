package com.platform.evidence.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Read-only projection of a {@code fact_value_history} row — one immutable record of a
 * fact's value changing (old → new) with attribution and cause.
 */
public record FactValueHistoryDto(
        UUID id,
        UUID factId,
        String oldValue,
        String newValue,
        UUID changedBy,
        String cause,
        Instant createdAt) {
}
