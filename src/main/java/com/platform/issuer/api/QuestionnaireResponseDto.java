package com.platform.issuer.api;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record QuestionnaireResponseDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        UUID issuerId,
        String definitionCode,
        Map<String, String> answers,
        UUID submittedBy,
        Instant submittedAt) {
}
