package com.platform.generation.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public service contract for the Generation module (§3.14, §9).
 */
public interface GenerationService {

    /**
     * Generates a Class A section via pure deterministic template substitution without any LLM calls.
     * Enforces zero hallucination risk (G1/G2).
     */
    DraftSectionDto generateClassA(GenerateSectionCommand cmd);

    /**
     * Registers or updates a section template.
     */
    SectionTemplateDto registerTemplate(String sectionCode, String sectionClass, String name, String content);

    /**
     * Retrieves all non-deleted draft sections for a filing.
     */
    List<DraftSectionDto> findSectionsByFiling(UUID filingId);

    /**
     * Retrieves a specific draft section by filing and code.
     */
    Optional<DraftSectionDto> findSectionByFilingAndCode(UUID filingId, String sectionCode);

    /**
     * Retrieves a specific section content snapshot by ID.
     */
    Optional<SectionVersionDto> findVersionById(UUID versionId);

    /**
     * Retrieves the complete version history for a draft section, newest first.
     */
    List<SectionVersionDto> findVersionHistory(UUID draftSectionId);

    /**
     * Generates a Class B section (structured tables + narrative wrappers) bound to extracted facts and
     * capital structure events (§9). Narrative wrappers are drafted only from bound verified facts, and
     * the generated section automatically undergoes G4 verification.
     */
    DraftSectionDto generateClassB(GenerateSectionCommand cmd);

    /**
     * Retrieves the evidence mapping coordinates for all facts bound to a specific section version (§5.3).
     */
    List<EvidenceMappingDto> findEvidenceMappingByVersion(UUID sectionVersionId);

    /**
     * Updates the review status of a draft section (e.g., IN_REVIEW, APPROVED, REJECTED, STALE).
     */
    void updateSectionReviewStatus(UUID draftSectionId, String reviewStatus);
}

