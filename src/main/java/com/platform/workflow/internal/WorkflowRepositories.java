package com.platform.workflow.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinition, UUID> {
    Optional<WorkflowDefinition> findFirstByNameOrderByDefinitionVersionDesc(String name);
    boolean existsByName(String name);
}

interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, UUID> {
    List<WorkflowInstance> findByFilingId(UUID filingId);
}

interface SlaTimerRepository extends JpaRepository<SlaTimer, UUID> {
    List<SlaTimer> findByStatusAndDueAtBefore(String status, Instant cutoff);
    List<SlaTimer> findByInstanceIdAndStatus(UUID instanceId, String status);
}
