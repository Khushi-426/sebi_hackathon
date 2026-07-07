package com.platform.evidence.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Read-only queries over the fact store. Deliberately separated from {@link FactService} to
 * allow read replicas and to keep the query surface auditable independently.
 */
public interface FactQueryService {

    /** Look up a single fact by primary key. */
    Optional<ExtractedFactDto> findById(UUID factId);

    /** All non-deleted facts in a filing. */
    List<ExtractedFactDto> findByFiling(UUID filingId);

    /** Facts in a filing filtered by entity type (e.g. "revenue_item"). */
    List<ExtractedFactDto> findByFilingAndEntityType(UUID filingId, String entityType);

    /**
     * The consistency engine's grouping key: all facts for the same logical identity
     * (filing + entity type + entity ref + field name). Multiple facts in this set
     * mean the same metric was extracted from different sources and must be reconciled.
     */
    List<ExtractedFactDto> findByLogicalIdentity(UUID filingId, String entityType,
                                                  String entityRef, String fieldName);

    /** All facts sourced from a particular document. */
    List<ExtractedFactDto> findByDocument(UUID sourceDocumentId);

    /**
     * Facts that have reached at least {@code minVerificationStatus} in the state machine.
     * Ordering: EXTRACTED &lt; USER_CONFIRMED &lt; CROSS_VALIDATED &lt; PROFESSIONAL_CERTIFIED.
     * Used by the rule engine to gate which facts are eligible for draft population.
     */
    List<ExtractedFactDto> findByFilingAndMinStatus(UUID filingId, String minVerificationStatus);
}
