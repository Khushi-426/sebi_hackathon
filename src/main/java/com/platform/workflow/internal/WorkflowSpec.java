package com.platform.workflow.internal;

import java.util.List;

/**
 * Deserialized shape of a workflow definition's JSON body (§10.2). States and transitions are data,
 * not code — a new approval chain is a definition edit, not a release.
 */
record WorkflowSpec(String initialState, List<State> states, List<Transition> transitions) {

    record State(String name, boolean terminal, int slaHours, String slaSeverity) {}

    record Transition(String event, String from, String to,
                      String requiredRole, String requiredCredential, String precondition) {}

    State state(String name) {
        return states.stream().filter(s -> s.name().equals(name)).findFirst().orElse(null);
    }

    Transition transition(String from, String event) {
        return transitions.stream()
                .filter(t -> t.from().equals(from) && t.event().equalsIgnoreCase(event))
                .findFirst().orElse(null);
    }
}
