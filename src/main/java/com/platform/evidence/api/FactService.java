package com.platform.evidence.api;

import java.util.UUID;

/**
 * The primary mutating interface for the fact store. Every state transition follows the
 * verification state machine:
 *
 * <pre>
 *   EXTRACTED → USER_CONFIRMED → CROSS_VALIDATED → PROFESSIONAL_CERTIFIED
 *                                                     ↗ (overlay)
 *                            FLAGGED_INCONSISTENT ──
 *   any state → INVALIDATED (terminal)
 * </pre>
 *
 * <p>Each mutating method audits via {@link com.platform.audit.api.AuditService} and
 * publishes the appropriate domain event within the same transaction.
 */
public interface FactService {

    /**
     * Record a new fact from extraction, questionnaire, or registry.
     * Initial verification status is {@code EXTRACTED}.
     */
    ExtractedFactDto record(RecordFactCommand cmd);

    /**
     * Confirm a fact: EXTRACTED → USER_CONFIRMED.
     *
     * @throws IllegalStateException if the current status is not {@code EXTRACTED}
     */
    ExtractedFactDto confirm(UUID factId, UUID confirmedBy);

    /**
     * Cross-validate a fact: USER_CONFIRMED → CROSS_VALIDATED.
     *
     * @throws IllegalStateException if the current status is not {@code USER_CONFIRMED}
     */
    ExtractedFactDto crossValidate(UUID factId);

    /**
     * Professionally certify a fact: → PROFESSIONAL_CERTIFIED.
     * Permission-gated to CA/CS professionals in the calling layer.
     *
     * @throws IllegalStateException if the current status is not {@code CROSS_VALIDATED}
     */
    ExtractedFactDto certify(UUID factId, UUID certifiedBy);

    /**
     * Invalidate a fact from any state (terminal). Preserves the full value history for
     * audit and compliance purposes.
     */
    ExtractedFactDto invalidate(UUID factId, UUID invalidatedBy, String cause);

    /**
     * Set or clear the inconsistency overlay flag. Used by the consistency engine — does
     * not change the verification status itself.
     */
    void flagInconsistent(UUID factId, boolean flag);

    /**
     * Update a fact's value, creating a {@code fact_value_history} entry for the old value.
     * The verification status is reset to {@code EXTRACTED} so the fact must be re-verified.
     */
    void updateValue(UUID factId, Object newValue, UUID changedBy, String cause);
}
