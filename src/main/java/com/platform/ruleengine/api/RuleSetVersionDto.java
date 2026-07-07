package com.platform.ruleengine.api;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RuleSetVersionDto(
        UUID id,
        String name,
        String exchangeScope,
        LocalDate effectiveDate,
        List<UUID> ruleIds,
        String status,
        UUID publishedBy,
        Instant publishedAt,
        Instant createdAt) {
}
