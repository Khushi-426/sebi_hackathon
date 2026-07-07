package com.platform.export.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ExportArtifactRepository extends JpaRepository<ExportArtifact, UUID> {
    List<ExportArtifact> findByExportJobId(UUID exportJobId);
    List<ExportArtifact> findByFilingId(UUID filingId);
}
