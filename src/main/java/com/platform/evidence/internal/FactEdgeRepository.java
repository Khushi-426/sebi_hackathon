package com.platform.evidence.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface FactEdgeRepository extends JpaRepository<FactEdge, UUID> {

    List<FactEdge> findByFromFactId(UUID fromFactId);

    List<FactEdge> findByToFactId(UUID toFactId);

    List<FactEdge> findByFromFactIdAndEdgeType(UUID fromFactId, String edgeType);

    List<FactEdge> findByToFactIdAndEdgeType(UUID toFactId, String edgeType);
}
