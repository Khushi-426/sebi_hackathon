package com.platform.verification.api;

import java.time.Instant;
import java.util.UUID;

public record ClaimCheckDto(
        UUID id,
        UUID organizationId,
        UUID verificationRunId,
        String claimText,
        String claimType,
        String claimedValue,
        UUID matchedFactId,
        String factValue,
        String normalizationApplied,
        String status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {}
