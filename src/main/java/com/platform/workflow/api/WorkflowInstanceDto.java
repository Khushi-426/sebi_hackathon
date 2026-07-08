package com.platform.workflow.api;

import java.time.Instant;
import java.util.UUID;

public record WorkflowInstanceDto(
        UUID id,
        UUID organizationId,
        UUID filingId,
        String definitionName,
        int definitionVersion,
        String subjectRef,
        String currentState,
        boolean terminal,
        Instant stateEnteredAt,
        Instant createdAt) {
}
