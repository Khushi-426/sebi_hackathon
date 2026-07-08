package com.platform.filing.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface FilingStatusHistoryRepository extends JpaRepository<FilingStatusHistory, UUID> {

    List<FilingStatusHistory> findByFilingIdOrderByCreatedAtAsc(UUID filingId);
}
