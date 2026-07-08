package com.platform.workflow.api;

import java.util.List;

public record WorkflowDefinitionDto(
        String name,
        int version,
        String initialState,
        List<String> states,
        List<TransitionDto> transitions) {

    /** One edge of the state machine plus its guards (§10.2). */
    public record TransitionDto(
            String event,
            String from,
            String to,
            String requiredRole,
            String requiredCredential,
            String precondition,
            int slaHours) {
    }
}
