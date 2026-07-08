package com.platform.filing.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The filing lifecycle state machine (§3.6): only declared edges are legal. */
class FilingStatusTest {

    @Test
    void happy_path_edges_are_allowed() {
        assertTrue(FilingStatus.DRAFT.canTransitionTo(FilingStatus.INTAKE));
        assertTrue(FilingStatus.INTAKE.canTransitionTo(FilingStatus.IN_PREPARATION));
        assertTrue(FilingStatus.IN_PREPARATION.canTransitionTo(FilingStatus.IN_REVIEW));
        assertTrue(FilingStatus.IN_REVIEW.canTransitionTo(FilingStatus.READY_TO_EXPORT));
        assertTrue(FilingStatus.READY_TO_EXPORT.canTransitionTo(FilingStatus.FILED));
        assertTrue(FilingStatus.FILED.canTransitionTo(FilingStatus.COMPLETED));
    }

    @Test
    void withdrawn_is_reachable_from_active_states_and_is_terminal() {
        assertTrue(FilingStatus.DRAFT.canTransitionTo(FilingStatus.WITHDRAWN));
        assertTrue(FilingStatus.IN_REVIEW.canTransitionTo(FilingStatus.WITHDRAWN));
        assertTrue(FilingStatus.WITHDRAWN.isTerminal());
        assertTrue(FilingStatus.COMPLETED.isTerminal());
    }

    @Test
    void illegal_skips_and_terminal_moves_are_rejected() {
        assertFalse(FilingStatus.DRAFT.canTransitionTo(FilingStatus.FILED));
        assertFalse(FilingStatus.DRAFT.canTransitionTo(FilingStatus.READY_TO_EXPORT));
        assertFalse(FilingStatus.COMPLETED.canTransitionTo(FilingStatus.FILED));
        assertFalse(FilingStatus.WITHDRAWN.canTransitionTo(FilingStatus.DRAFT));
    }
}
