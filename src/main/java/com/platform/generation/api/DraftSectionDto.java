package com.platform.generation.api;

import java.time.Instant;
import java.util.UUID;

public record DraftSectionDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        String sectionCode,
        String sectionClass,
        UUID currentSectionVersionId,
        String reviewStatus,
        String generationMethod,
        Instant createdAt,
        Instant updatedAt
) {}
