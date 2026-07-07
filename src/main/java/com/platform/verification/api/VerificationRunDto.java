package com.platform.verification.api;

import java.time.Instant;
import java.util.UUID;

public record VerificationRunDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID sectionVersionId,
        String status,
        int totalClaims,
        int passedClaims,
        int failedClaims,
        Instant executedAt,
        long executionTimeMs,
        Instant createdAt,
        Instant updatedAt
) {}
