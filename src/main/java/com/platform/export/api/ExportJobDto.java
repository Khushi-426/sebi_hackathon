package com.platform.export.api;

import java.time.Instant;
import java.util.UUID;

public record ExportJobDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        String exportType,
        String status,
        String artifactS3Key,
        String contentHash,
        String errorMessage,
        Instant createdAt
) {}
