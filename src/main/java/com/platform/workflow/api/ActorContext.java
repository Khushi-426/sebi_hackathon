package com.platform.workflow.api;

import java.util.Set;
import java.util.UUID;

/**
 * Who is attempting a transition and what they carry. Transition guards evaluate against this:
 * a required role and/or a required professional credential (CA/CS/DIN) must be present, which is how
 * "the merchant banker is the actor who finalizes" becomes mechanical rather than conventional (G5).
 */
public record ActorContext(UUID userId, String role, Set<String> credentials) {

    public boolean hasRole(String required) {
        return required == null || required.isBlank() || required.equalsIgnoreCase(role);
    }

    public boolean hasCredential(String required) {
        return required == null || required.isBlank()
                || (credentials != null && credentials.stream().anyMatch(required::equalsIgnoreCase));
    }
}
