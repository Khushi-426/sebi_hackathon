package com.platform.filing.api;

import java.util.Set;

/**
 * The filing lifecycle state machine (§3.6). Allowed transitions are declared here so an illegal
 * move is caught in one place and can be logged as a security event rather than silently applied.
 */
public enum FilingStatus {
    DRAFT,
    INTAKE,
    IN_PREPARATION,
    IN_REVIEW,
    READY_TO_EXPORT,
    FILED,
    RESPONDING_TO_QUERIES,
    UDRHP,
    WITHDRAWN,
    COMPLETED;

    /**
     * States reachable in one step. WITHDRAWN is reachable from any non-terminal state (a mandate can
     * be abandoned at any time); COMPLETED and WITHDRAWN are terminal.
     */
    public Set<FilingStatus> allowedNext() {
        return switch (this) {
            case DRAFT -> Set.of(INTAKE, WITHDRAWN);
            case INTAKE -> Set.of(IN_PREPARATION, WITHDRAWN);
            case IN_PREPARATION -> Set.of(IN_REVIEW, WITHDRAWN);
            case IN_REVIEW -> Set.of(IN_PREPARATION, READY_TO_EXPORT, WITHDRAWN);
            case READY_TO_EXPORT -> Set.of(IN_REVIEW, FILED, WITHDRAWN);
            case FILED -> Set.of(RESPONDING_TO_QUERIES, COMPLETED, WITHDRAWN);
            case RESPONDING_TO_QUERIES -> Set.of(UDRHP, WITHDRAWN);
            case UDRHP -> Set.of(FILED, COMPLETED, WITHDRAWN);
            case WITHDRAWN, COMPLETED -> Set.of();
        };
    }

    public boolean canTransitionTo(FilingStatus target) {
        return allowedNext().contains(target);
    }

    public boolean isTerminal() {
        return allowedNext().isEmpty();
    }
}
