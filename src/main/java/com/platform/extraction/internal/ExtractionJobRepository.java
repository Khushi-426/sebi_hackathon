package com.platform.extraction.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Package-private repository for {@link ExtractionJob} entities. Spring Data derives the
 * query implementations at boot time; the interface never leaks past the module boundary.
 */
interface ExtractionJobRepository extends JpaRepository<ExtractionJob, UUID> {

    /** All jobs for a given source document, in insertion order. */
    List<ExtractionJob> findBySourceDocumentId(UUID sourceDocumentId);

    /** Jobs for a filing in a particular status (e.g. all PENDING jobs for retry dispatch). */
    List<ExtractionJob> findByFilingIdAndStatus(UUID filingId, String status);
}
