package com.platform.evidence.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactService;
import com.platform.evidence.api.RecordFactCommand;
import com.platform.evidence.events.FactCertified;
import com.platform.evidence.events.FactConfirmed;
import com.platform.evidence.events.FactCreated;
import com.platform.evidence.events.FactInvalidated;
import com.platform.evidence.events.FactUpdated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
class FactServiceImpl implements FactService {

    private static final String ENTITY_TYPE = "extracted_fact";

    private final ExtractedFactRepository repository;
    private final FactValueHistoryRepository historyRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    FactServiceImpl(
            ExtractedFactRepository repository,
            FactValueHistoryRepository historyRepository,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.repository = repository;
        this.historyRepository = historyRepository;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public ExtractedFactDto record(RecordFactCommand cmd) {
        ExtractedFact fact = new ExtractedFact(
                cmd.organizationId(),
                cmd.filingId(),
                cmd.entityType(),
                cmd.entityRef(),
                cmd.fieldName(),
                cmd.valueJson(),
                cmd.valueNumeric(),
                cmd.valueDate(),
                cmd.valueText(),
                cmd.unit(),
                cmd.sourceDocumentId(),
                cmd.sourceChannel(),
                cmd.pageNumber(),
                cmd.boundingBox(),
                cmd.extractionMethod(),
                cmd.extractionSchemaVersion(),
                cmd.confidence());

        fact = repository.save(fact);

        auditService.record(AuditEntry.created(ENTITY_TYPE, fact.getId(), cmd.valueJson()));
        events.publishEvent(new FactCreated(
                fact.getId(),
                fact.getOrganizationId(),
                fact.getFilingId(),
                fact.getEntityType(),
                fact.getEntityRef(),
                fact.getFieldName(),
                fact.getSourceChannel()));

        return fact.toDto();
    }

    @Override
    @Transactional
    public ExtractedFactDto confirm(UUID factId, UUID confirmedBy) {
        ExtractedFact fact = getFactOrThrow(factId);
        if (!"EXTRACTED".equals(fact.getVerificationStatus())) {
            throw new IllegalStateException("Fact must be in EXTRACTED state to be confirmed; current state is "
                    + fact.getVerificationStatus());
        }

        fact.setVerificationStatus("USER_CONFIRMED");
        fact = repository.save(fact);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, fact.getId(), "EXTRACTED -> USER_CONFIRMED by " + confirmedBy));
        events.publishEvent(new FactConfirmed(
                fact.getId(),
                fact.getOrganizationId(),
                fact.getFilingId(),
                fact.getEntityType(),
                fact.getFieldName(),
                confirmedBy));

        return fact.toDto();
    }

    @Override
    @Transactional
    public ExtractedFactDto crossValidate(UUID factId) {
        ExtractedFact fact = getFactOrThrow(factId);
        if (!"USER_CONFIRMED".equals(fact.getVerificationStatus())) {
            throw new IllegalStateException("Fact must be in USER_CONFIRMED state to be cross-validated; current state is "
                    + fact.getVerificationStatus());
        }

        fact.setVerificationStatus("CROSS_VALIDATED");
        fact = repository.save(fact);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, fact.getId(), "USER_CONFIRMED -> CROSS_VALIDATED"));
        return fact.toDto();
    }

    @Override
    @Transactional
    public ExtractedFactDto certify(UUID factId, UUID certifiedBy) {
        ExtractedFact fact = getFactOrThrow(factId);
        if (!"CROSS_VALIDATED".equals(fact.getVerificationStatus())) {
            throw new IllegalStateException("Fact must be in CROSS_VALIDATED state to be certified; current state is "
                    + fact.getVerificationStatus());
        }

        fact.setVerificationStatus("PROFESSIONAL_CERTIFIED");
        fact = repository.save(fact);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, fact.getId(), "CROSS_VALIDATED -> PROFESSIONAL_CERTIFIED by " + certifiedBy));
        events.publishEvent(new FactCertified(
                fact.getId(),
                fact.getOrganizationId(),
                fact.getFilingId(),
                fact.getEntityType(),
                fact.getFieldName(),
                certifiedBy));

        return fact.toDto();
    }

    @Override
    @Transactional
    public ExtractedFactDto invalidate(UUID factId, UUID invalidatedBy, String cause) {
        ExtractedFact fact = getFactOrThrow(factId);
        String oldStatus = fact.getVerificationStatus();
        fact.setVerificationStatus("INVALIDATED");
        fact = repository.save(fact);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, fact.getId(), oldStatus + " -> INVALIDATED: " + cause));
        events.publishEvent(new FactInvalidated(
                fact.getId(),
                fact.getOrganizationId(),
                fact.getFilingId(),
                fact.getEntityType(),
                fact.getFieldName(),
                cause));

        return fact.toDto();
    }

    @Override
    @Transactional
    public void flagInconsistent(UUID factId, boolean flag) {
        ExtractedFact fact = getFactOrThrow(factId);
        fact.setInconsistencyFlag(flag);
        repository.save(fact);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, fact.getId(), "Inconsistency flag set to " + flag));
    }

    @Override
    @Transactional
    public void updateValue(UUID factId, Object newValue, UUID changedBy, String cause) {
        ExtractedFact fact = getFactOrThrow(factId);
        String oldJson = fact.getValueJson();
        String newJson = newValue instanceof String str ? str : String.valueOf(newValue);

        FactValueHistory history = new FactValueHistory(factId, oldJson, newJson, changedBy, cause);
        historyRepository.save(history);

        fact.setValueJson(newJson);
        fact.setVerificationStatus("EXTRACTED");
        fact = repository.save(fact);

        auditService.record(AuditEntry.updated(ENTITY_TYPE, fact.getId(), oldJson, newJson));
        events.publishEvent(new FactUpdated(
                fact.getId(),
                fact.getOrganizationId(),
                fact.getFilingId(),
                fact.getEntityType(),
                fact.getFieldName(),
                cause));
    }

    private ExtractedFact getFactOrThrow(UUID factId) {
        return repository.findById(factId)
                .filter(f -> f.getDeletedAt() == null)
                .orElseThrow(() -> new IllegalArgumentException("Extracted fact not found: " + factId));
    }
}
