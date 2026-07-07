package com.platform.generation.api;

import java.time.Instant;
import java.util.UUID;

public record SectionVersionDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID draftSectionId,
        int versionNumber,
        String content,
        String contentHash,
        String evidenceFactIdsJson,
        UUID promptVersionId,
        String createdBy,
        Instant createdAt
) {}
