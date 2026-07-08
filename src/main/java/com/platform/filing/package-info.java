/**
 * Filing module — the aggregate root of a DRHP attempt (§3.6).
 *
 * <p>Creating a filing pins the {@code rule_set_version} effective on its start date (guardrail G3 —
 * a filing evaluates against its pinned rules forever), establishes engagement scope, and starts the
 * lifecycle state machine
 * {@code DRAFT → INTAKE → IN_PREPARATION → IN_REVIEW → READY_TO_EXPORT → FILED →
 * RESPONDING_TO_QUERIES → UDRHP → WITHDRAWN/COMPLETED}. Illegal transitions are rejected in code and
 * logged as security-relevant events. On {@code RuleSetPublished} it runs impact analysis — surfacing
 * (never silently re-pinning) in-progress filings whose pinned set differs from the new one.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Filing")
package com.platform.filing;
