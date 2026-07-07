package com.platform.ruleengine.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RuleEvaluationDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID ruleId,
        String ruleCode,
        UUID ruleSetVersionId,
        String status,
        List<UUID> evidenceFactIds,
        String inputSnapshot,
        Instant evaluatedAt,
        String engineVersion,
        String failureReason) {
}
