package com.platform.export.api;

import java.time.Instant;
import java.util.UUID;

public record ExportArtifactDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID exportJobId,
        String artifactType,
        String filename,
        String s3Key,
        String contentHash,
        String summaryJson,
        Instant createdAt
) {}
