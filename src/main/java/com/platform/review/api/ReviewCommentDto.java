package com.platform.review.api;

import java.time.Instant;
import java.util.UUID;

public record ReviewCommentDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID draftSectionId,
        UUID factId,
        UUID authorId,
        String authorRole,
        String content,
        boolean resolved,
        UUID parentCommentId,
        Instant createdAt
) {}
