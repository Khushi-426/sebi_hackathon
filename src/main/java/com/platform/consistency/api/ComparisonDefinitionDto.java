package com.platform.consistency.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ComparisonDefinitionDto(
        UUID id,
        String checkCode,
        String checkName,
        String sourceAType,
        String sourceBType,
        String toleranceType,
        BigDecimal toleranceValue,
        String severity,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
