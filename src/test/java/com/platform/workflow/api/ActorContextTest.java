package com.platform.workflow.api;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Transition-guard evaluation (§10.2): role and credential gates make human authority mechanical. */
class ActorContextTest {

    @Test
    void role_guard_matches_case_insensitively_and_permits_empty_requirement() {
        ActorContext ca = new ActorContext(UUID.randomUUID(), "CA", Set.of("CA"));
        assertTrue(ca.hasRole("ca"));
        assertTrue(ca.hasRole(null));
        assertTrue(ca.hasRole(""));
        assertFalse(ca.hasRole("MERCHANT_BANKER"));
    }

    @Test
    void credential_guard_requires_the_named_credential_when_present() {
        ActorContext mbAnalyst = new ActorContext(UUID.randomUUID(), "MB_ANALYST", Set.of());
        assertTrue(mbAnalyst.hasCredential(null));           // no credential required
        assertFalse(mbAnalyst.hasCredential("CA"));          // analyst cannot certify

        ActorContext ca = new ActorContext(UUID.randomUUID(), "CA", Set.of("CA", "DIN"));
        assertTrue(ca.hasCredential("CA"));
        assertTrue(ca.hasCredential("din"));
    }
}
