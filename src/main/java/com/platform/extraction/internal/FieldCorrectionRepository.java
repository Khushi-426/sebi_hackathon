package com.platform.extraction.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Package-private repository for {@link FieldCorrection} entities. Corrections are append-only
 * and feed the extraction feedback loop.
 */
interface FieldCorrectionRepository extends JpaRepository<FieldCorrection, UUID> {

    /** All corrections applied to fields from a given extraction job. */
    List<FieldCorrection> findByExtractionJobId(UUID jobId);
}
