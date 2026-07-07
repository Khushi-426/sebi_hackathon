package com.platform.evidence.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface FactValueHistoryRepository extends JpaRepository<FactValueHistory, UUID> {

    List<FactValueHistory> findByFactIdOrderByCreatedAtAsc(UUID factId);
}
