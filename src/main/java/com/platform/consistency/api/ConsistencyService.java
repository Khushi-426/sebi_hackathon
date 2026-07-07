package com.platform.consistency.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public contract for the Consistency module (§3.12).
 */
public interface ConsistencyService {

    /**
     * Evaluates all cross-source consistency definitions against a filing's current facts and registry snapshots.
     * Enforces G2/G6: deterministic Java calculation.
     */
    List<ConsistencyCheckDto> evaluateFiling(UUID filingId);

    /**
     * Evaluates all cross-source consistency definitions with explicit organization ID.
     */
    List<ConsistencyCheckDto> evaluateFiling(UUID organizationId, UUID filingId);

    /**
     * Retrieves all non-deleted consistency checks for a filing.
     */
    List<ConsistencyCheckDto> findChecksByFiling(UUID filingId);

    /**
     * Resolves or explains a raised consistency check.
     */
    ConsistencyCheckDto resolveCheck(UUID checkId, String explanation, UUID resolvedBy);

    /**
     * Dismisses a raised consistency check.
     */
    ConsistencyCheckDto dismissCheck(UUID checkId, String reason, UUID dismissedBy);

    /**
     * Registers or updates a comparison definition.
     */
    ComparisonDefinitionDto registerDefinition(String checkCode, String checkName, String sourceAType,
                                               String sourceBType, String toleranceType, BigDecimal toleranceValue,
                                               String severity);

    /**
     * Retrieves a specific check by ID.
     */
    Optional<ConsistencyCheckDto> findCheckById(UUID checkId);
}
