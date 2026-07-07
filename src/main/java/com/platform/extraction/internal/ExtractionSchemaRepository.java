package com.platform.extraction.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Package-private repository for {@link ExtractionSchemaEntity} entities. The active schema
 * for a doc type is the one used when dispatching new extraction jobs.
 */
interface ExtractionSchemaRepository extends JpaRepository<ExtractionSchemaEntity, UUID> {

    /** Find the currently active schema for a doc type (at most one should be active). */
    Optional<ExtractionSchemaEntity> findByDocTypeAndActiveTrue(String docType);

    /** Find a specific schema version for a doc type (for migration / rollback). */
    Optional<ExtractionSchemaEntity> findByDocTypeAndSchemaVersion(String docType, int schemaVersion);
}
