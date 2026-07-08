package com.platform.issuer.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record IssuerDto(
        UUID id,
        UUID organizationId,
        String cin,
        String pan,
        String gstin,
        String legalName,
        String nicCode,
        LocalDate incorporationDate,
        String registeredOffice,
        Instant createdAt,
        Instant updatedAt) {
}
