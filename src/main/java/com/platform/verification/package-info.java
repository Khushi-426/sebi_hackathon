/**
 * Verification module — automated G4 Document Binder gate (§3.15, §0).
 *
 * <p>Audits every generated section version before human review. Extracts all numerical and date
 * claims from generated text, normalizes units (e.g., crores vs lakhs), and verifies that each claim
 * resolves to an extracted fact bound to the section (via evidence_fact_ids). Any unresolvable
 * claim blocks the section from entering the review queue, ensuring zero silent hallucinations.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Verification")
package com.platform.verification;
