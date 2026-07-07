package com.platform.registry.api;

import java.time.Instant;
import java.util.UUID;

public record GrantConsentCommand(
        UUID organizationId,
        UUID issuerId,
        String scope,
        UUID grantedBy,
        Instant expiresAt,
        String consentArtifactS3Key) {
}
