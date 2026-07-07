package com.platform.evidence.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ExtractedFactRepository extends JpaRepository<ExtractedFact, UUID> {

    List<ExtractedFact> findByFilingIdAndDeletedAtIsNull(UUID filingId);

    List<ExtractedFact> findByFilingIdAndEntityTypeAndDeletedAtIsNull(UUID filingId, String entityType);

    List<ExtractedFact> findByFilingIdAndEntityTypeAndEntityRefAndFieldNameAndDeletedAtIsNull(
            UUID filingId, String entityType, String entityRef, String fieldName);

    List<ExtractedFact> findBySourceDocumentIdAndDeletedAtIsNull(UUID sourceDocumentId);

    List<ExtractedFact> findByFilingIdAndVerificationStatusInAndDeletedAtIsNull(UUID filingId, List<String> statuses);
}
