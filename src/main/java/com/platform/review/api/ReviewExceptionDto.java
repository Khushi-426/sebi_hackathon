package com.platform.review.api;

import java.time.Instant;
import java.util.UUID;

public record ReviewExceptionDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        String exceptionType,
        UUID referenceId,
        String severity,
        String title,
        String description,
        String status,
        UUID resolvedBy,
        Instant resolvedAt,
        String resolutionNote
) {}
