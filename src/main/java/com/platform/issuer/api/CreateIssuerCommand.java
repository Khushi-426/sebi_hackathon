package com.platform.issuer.api;

import java.time.LocalDate;
import java.util.UUID;

public record CreateIssuerCommand(
        UUID organizationId,
        String cin,
        String pan,
        String gstin,
        String legalName,
        String nicCode,
        LocalDate incorporationDate,
        String registeredOffice) {
}
