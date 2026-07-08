/**
 * Workflow module — the purpose-built, database-backed state-machine engine (§10).
 *
 * <p>Workflows (filing lifecycle, section-approval chain, exception resolution, rule publication) are
 * versioned data: states, transitions, per-transition guards (required role, required credential,
 * precondition), SLA per state, escalation chain. The engine makes human authority non-bypassable
 * (guardrails G4/G5) — no transition to a finalized state is possible without a role-appropriate,
 * credential-appropriate human action, enforced in code. In-flight instances stay pinned to their
 * definition version; SLA timers are swept on a schedule and breaches land in the exception queue.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Workflow")
package com.platform.workflow;
