package com.platform.issuer.api;

import java.util.Map;
import java.util.UUID;

/** Answers keyed by question code. Unknown or unanswered codes are ignored during materialization. */
public record SubmitQuestionnaireCommand(
        UUID organizationId,
        UUID filingId,
        UUID issuerId,
        String definitionCode,
        UUID submittedBy,
        Map<String, String> answers) {
}
