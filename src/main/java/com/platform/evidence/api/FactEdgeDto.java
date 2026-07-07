package com.platform.evidence.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Read-only projection of a {@code fact_edge} row — a typed, directed relationship
 * between two facts or between a fact and a section.
 */
public record FactEdgeDto(
        UUID id,
        UUID fromFactId,
        String fromEntityRef,
        UUID toFactId,
        UUID toSectionId,
        String edgeType,
        String createdBySystem,
        Instant createdAt) {
}
