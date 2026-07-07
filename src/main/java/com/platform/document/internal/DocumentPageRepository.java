package com.platform.document.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data repository for {@link DocumentPage}. Package-private.
 */
interface DocumentPageRepository extends JpaRepository<DocumentPage, UUID> {

    /** All pages for a document, ordered by page number. */
    List<DocumentPage> findBySourceDocumentIdOrderByPageNumber(UUID sourceDocumentId);
}
