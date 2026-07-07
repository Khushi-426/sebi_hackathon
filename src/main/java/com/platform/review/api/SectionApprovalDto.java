package com.platform.review.api;

import java.time.Instant;
import java.util.UUID;

public record SectionApprovalDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID draftSectionId,
        UUID sectionVersionId,
        String contentHash,
        String role,
        String status,
        UUID approvedBy,
        Instant approvedAt,
        String comment
) {}
