package com.platform.capitalstructure.api;

import java.time.Instant;
import java.util.UUID;

public record ShareholderDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        String name,
        String pan,
        String partyType,
        UUID directorId,
        Instant createdAt) {
}
