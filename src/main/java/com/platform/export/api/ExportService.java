package com.platform.export.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExportService {

    /**
     * Renders Form A Lead Manager Due Diligence Certificate under Schedule V of SEBI ICDR Regulations.
     * Enforces that all sections are APPROVED and all blocking exceptions are RESOLVED.
     */
    ExportJobDto generateFormA(UUID organizationId, UUID filingId, UUID actorId);

    /**
     * Renders Form G Certificate of compliance with SME eligibility criteria.
     */
    ExportJobDto generateFormG(UUID organizationId, UUID filingId, UUID actorId);

    /**
     * Renders the complete Evidence Binder appendix mapping every generated figure to its source bounding box.
     */
    ExportJobDto exportEvidenceBinder(UUID organizationId, UUID filingId, UUID actorId);

    Optional<ExportJobDto> findJobById(UUID jobId);

    List<ExportJobDto> findJobsByFiling(UUID filingId);

    List<ExportArtifactDto> findArtifactsByJob(UUID jobId);
}
