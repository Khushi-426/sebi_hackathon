package com.platform.evidence.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.evidence.api.FactEdgeDto;
import com.platform.evidence.api.FactGraphService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
class FactGraphServiceImpl implements FactGraphService {

    private static final String ENTITY_TYPE = "fact_edge";

    private final FactEdgeRepository repository;
    private final AuditService auditService;

    FactGraphServiceImpl(FactEdgeRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public void addEdge(UUID fromFactId, UUID toFactId, String edgeType, String createdBySystem) {
        FactEdge edge = FactEdge.factToFact(fromFactId, toFactId, edgeType, createdBySystem);
        edge = repository.save(edge);
        auditService.record(AuditEntry.created(ENTITY_TYPE, edge.getId(), edgeType + ": fact -> fact"));
    }

    @Override
    @Transactional
    public void addEdgeToSection(UUID fromFactId, UUID toSectionId, String edgeType, String createdBySystem) {
        FactEdge edge = FactEdge.factToSection(fromFactId, toSectionId, edgeType, createdBySystem);
        edge = repository.save(edge);
        auditService.record(AuditEntry.created(ENTITY_TYPE, edge.getId(), edgeType + ": fact -> section"));
    }

    @Override
    @Transactional
    public void addEdgeByEntityRef(String fromEntityRef, UUID toFactId, String edgeType, String createdBySystem) {
        FactEdge edge = FactEdge.entityRefToFact(fromEntityRef, toFactId, edgeType, createdBySystem);
        edge = repository.save(edge);
        auditService.record(AuditEntry.created(ENTITY_TYPE, edge.getId(), edgeType + ": entityRef -> fact"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FactEdgeDto> findDependents(UUID factId) {
        return repository.findByFromFactId(factId).stream()
                .map(FactEdge::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FactEdgeDto> findProvenance(UUID factId) {
        return repository.findByToFactId(factId).stream()
                .map(FactEdge::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void removeEdge(UUID edgeId) {
        if (repository.existsById(edgeId)) {
            repository.deleteById(edgeId);
            auditService.record(AuditEntry.transition(ENTITY_TYPE, edgeId, "Removed edge"));
        }
    }
}
