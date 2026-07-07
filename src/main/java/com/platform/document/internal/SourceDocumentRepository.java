package com.platform.document.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data repository for {@link SourceDocument}. Package-private — only the internal
 * service implementation accesses the entity directly.
 */
interface SourceDocumentRepository extends JpaRepository<SourceDocument, UUID> {

    /** Used for SHA-256 deduplication within a filing (partial-unique-index mirror). */
    Optional<SourceDocument> findByFilingIdAndSha256(UUID filingId, String sha256);

    /** All non-deleted documents for a filing. */
    List<SourceDocument> findByFilingIdAndDeletedAtIsNull(UUID filingId);

    /** Non-deleted documents for a filing filtered by status. */
    List<SourceDocument> findByFilingIdAndStatusAndDeletedAtIsNull(UUID filingId, String status);
}
