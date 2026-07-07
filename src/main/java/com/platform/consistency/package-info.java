/**
 * Consistency module — deterministic cross-source triangulation (§3.12, §5.4).
 *
 * <p>Triangulates issuer-declared facts (financial statements, PAS-3, questionnaires) against
 * external data rails (MCA21 charges, EPFO headcount, ECourts litigation, GSTN turnover) within
 * versioned tolerance bands. Enforces Guardrails G2 and G6: detection and mathematical comparison
 * run in deterministic Java code; no LLM ever computes discrepancies or workflow state changes.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Consistency")
package com.platform.consistency;
