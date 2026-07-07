package com.platform.ruleengine.api;

import java.time.LocalDate;
import java.util.UUID;

public record EvaluateFilingCommand(
        UUID organizationId,
        UUID filingId,
        UUID ruleSetVersionId,
        LocalDate evaluationDate) {
}
