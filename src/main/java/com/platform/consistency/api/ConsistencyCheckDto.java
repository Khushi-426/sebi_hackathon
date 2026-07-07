package com.platform.consistency.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ConsistencyCheckDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        String checkCode,
        UUID sourceAFactId,
        String sourceAValue,
        String sourceBRef,
        String sourceBValue,
        BigDecimal deltaValue,
        BigDecimal deltaPercentage,
        String status,
        String explanation,
        UUID resolvedBy,
        Instant resolvedAt,
        Instant createdAt,
        Instant updatedAt
) {}
