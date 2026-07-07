package com.platform.registry.api;

import java.time.Instant;
import java.util.UUID;

public record ConsentRecordDto(
        UUID id,
        UUID organizationId,
        UUID issuerId,
        String scope,
        UUID grantedBy,
        Instant grantedAt,
        Instant expiresAt,
        Instant revokedAt,
        String consentArtifactS3Key,
        String status,
        Instant createdAt) {
}
