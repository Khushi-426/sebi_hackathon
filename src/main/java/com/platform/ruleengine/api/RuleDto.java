package com.platform.ruleengine.api;

import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

public record RuleDto(
        UUID id,
        String ruleCode,
        String exchangeScope,
        String category,
        String severity,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        String citation,
        String requirementText,
        String conditionLogic,
        int priority,
        String minFactStatus,
        Instant createdAt) {
}
