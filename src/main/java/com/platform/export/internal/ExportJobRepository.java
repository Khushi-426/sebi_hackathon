package com.platform.export.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ExportJobRepository extends JpaRepository<ExportJob, UUID> {
    List<ExportJob> findByFilingIdOrderByCreatedAtDesc(UUID filingId);
}
