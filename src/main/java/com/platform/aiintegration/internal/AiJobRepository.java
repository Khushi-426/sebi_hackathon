package com.platform.aiintegration.internal;

import com.platform.aiintegration.api.AiJobService.JobType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface AiJobRepository extends JpaRepository<AiJob, UUID> {

    List<AiJob> findBySourceDocumentId(UUID sourceDocumentId);

    List<AiJob> findByFilingIdAndJobTypeAndStatus(UUID filingId, JobType jobType, String status);

    List<AiJob> findTop10ByStatusOrderByDispatchedAtAsc(String status);
}
