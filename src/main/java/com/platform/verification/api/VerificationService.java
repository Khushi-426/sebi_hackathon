package com.platform.verification.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public contract for the Verification module (§3.15, G4).
 */
public interface VerificationService {

    /**
     * Executes an automated G4 verification pass on a generated section version.
     * Enforces G2/G6: deterministic Java parsing and claim resolution against bound evidence facts.
     */
    VerificationRunDto verifySectionVersion(UUID sectionVersionId);

    /**
     * Executes an automated G4 verification pass with explicit organization ID.
     */
    VerificationRunDto verifySectionVersion(UUID organizationId, UUID sectionVersionId);

    /**
     * Retrieves the latest verification run for a section version.
     */
    Optional<VerificationRunDto> findLatestRunBySectionVersion(UUID sectionVersionId);

    /**
     * Retrieves all claim checks performed during a verification run.
     */
    List<ClaimCheckDto> findClaimsByRun(UUID verificationRunId);

    /**
     * Retrieves only failed or unresolved claims for a verification run.
     */
    List<ClaimCheckDto> findFailedClaimsByRun(UUID verificationRunId);

    /**
     * Retrieves all verification runs for a filing.
     */
    List<VerificationRunDto> findRunsByFiling(UUID filingId);
}
