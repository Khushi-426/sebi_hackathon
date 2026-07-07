package com.platform.registry.api;

import java.time.Instant;
import java.util.UUID;

public record RegistrySnapshotDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID issuerId,
        String source,
        Instant pulledAt,
        String payloadS3Key,
        String payloadHash,
        String diffFromPrevious,
        String status,
        Instant createdAt) {
}
