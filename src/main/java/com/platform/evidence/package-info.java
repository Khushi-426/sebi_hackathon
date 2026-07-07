/**
 * Evidence module — the heart of the platform (design §3.9, §5, §6).
 *
 * <p>Owns the {@code extracted_fact} store, the fact graph ({@code fact_edge}), fact
 * versioning ({@code fact_value_history}), and the verification-status state machine
 * (EXTRACTED → USER_CONFIRMED → CROSS_VALIDATED → PROFESSIONAL_CERTIFIED, with
 * FLAGGED_INCONSISTENT as an overlay and INVALIDATED as a terminal state).
 *
 * <p>Thesis: evidence becomes truth, not documents. Every number in a draft resolves to
 * a fact with a source pointer (document + page + bounding box) or is marked UNVERIFIED.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Evidence")
package com.platform.evidence;
