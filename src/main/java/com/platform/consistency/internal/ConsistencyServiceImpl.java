package com.platform.consistency.internal;

import com.platform.consistency.api.ComparisonDefinitionDto;
import com.platform.consistency.api.ConsistencyCheckDto;
import com.platform.consistency.api.ConsistencyService;
import com.platform.consistency.events.ConsistencyFlagRaised;
import com.platform.consistency.events.ConsistencyFlagResolved;
import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
class ConsistencyServiceImpl implements ConsistencyService {

    private static final String ENTITY_CONSISTENCY_CHECK = "consistency_check";
    private static final String ENTITY_COMPARISON_DEF = "comparison_definition";

    private final ComparisonDefinitionRepository defRepository;
    private final ConsistencyCheckRepository checkRepository;
    private final TriangulationEngine engine;
    private final FactQueryService factQueryService;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    ConsistencyServiceImpl(ComparisonDefinitionRepository defRepository,
                           ConsistencyCheckRepository checkRepository,
                           TriangulationEngine engine,
                           FactQueryService factQueryService,
                           AuditService auditService,
                           ApplicationEventPublisher eventPublisher) {
        this.defRepository = defRepository;
        this.checkRepository = checkRepository;
        this.engine = engine;
        this.factQueryService = factQueryService;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<ConsistencyCheckDto> evaluateFiling(UUID filingId) {
        // Resolve organizationId from existing facts or default fallback
        List<ExtractedFactDto> facts = factQueryService.findByFiling(filingId);
        UUID orgId = facts.isEmpty() ? UUID.fromString("00000000-0000-0000-0000-000000000000") : facts.get(0).organizationId();
        return evaluateFiling(orgId, filingId);
    }

    @Override
    public List<ConsistencyCheckDto> evaluateFiling(UUID organizationId, UUID filingId) {
        List<ComparisonDefinition> activeDefs = defRepository.findByActiveTrue();
        List<ConsistencyCheck> computedChecks = engine.evaluate(organizationId, filingId, activeDefs);
        List<ConsistencyCheckDto> results = new ArrayList<>();

        for (ConsistencyCheck check : computedChecks) {
            Optional<ConsistencyCheck> existingOpt = checkRepository.findByFilingIdAndCheckCodeAndDeletedAtIsNull(filingId, check.getCheckCode());
            if (existingOpt.isPresent()) {
                ConsistencyCheck existing = existingOpt.get();
                if (!"RESOLVED".equals(existing.getStatus()) && !"DISMISSED".equals(existing.getStatus())) {
                    results.add(existing.toDto());
                }
                continue;
            }

            ConsistencyCheck saved = checkRepository.save(check);
            auditService.record(AuditEntry.created(ENTITY_CONSISTENCY_CHECK, saved.getId(),
                    "Consistency flag raised for check: " + saved.getCheckCode() + ", delta: " + saved.getDeltaValue()));

            eventPublisher.publishEvent(new ConsistencyFlagRaised(
                    saved.getId(),
                    saved.getOrganizationId(),
                    saved.getFilingId(),
                    saved.getCheckCode(),
                    saved.getSourceAValue(),
                    saved.getSourceBValue(),
                    saved.getDeltaValue(),
                    "BLOCKING"
            ));

            results.add(saved.toDto());
        }

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsistencyCheckDto> findChecksByFiling(UUID filingId) {
        return checkRepository.findByFilingIdAndDeletedAtIsNull(filingId)
                .stream()
                .map(ConsistencyCheck::toDto)
                .toList();
    }

    @Override
    public ConsistencyCheckDto resolveCheck(UUID checkId, String explanation, UUID resolvedBy) {
        ConsistencyCheck check = checkRepository.findById(checkId)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException("Consistency check not found: " + checkId));

        check.resolve(explanation, resolvedBy);
        check = checkRepository.save(check);

        auditService.record(AuditEntry.transition(ENTITY_CONSISTENCY_CHECK, check.getId(),
                "Resolved by " + resolvedBy + " with explanation: " + explanation));

        eventPublisher.publishEvent(new ConsistencyFlagResolved(
                check.getId(),
                check.getOrganizationId(),
                check.getFilingId(),
                check.getCheckCode(),
                check.getStatus(),
                explanation,
                resolvedBy
        ));

        return check.toDto();
    }

    @Override
    public ConsistencyCheckDto dismissCheck(UUID checkId, String reason, UUID dismissedBy) {
        ConsistencyCheck check = checkRepository.findById(checkId)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException("Consistency check not found: " + checkId));

        check.dismiss(reason, dismissedBy);
        check = checkRepository.save(check);

        auditService.record(AuditEntry.transition(ENTITY_CONSISTENCY_CHECK, check.getId(),
                "Dismissed by " + dismissedBy + " with reason: " + reason));

        eventPublisher.publishEvent(new ConsistencyFlagResolved(
                check.getId(),
                check.getOrganizationId(),
                check.getFilingId(),
                check.getCheckCode(),
                check.getStatus(),
                reason,
                dismissedBy
        ));

        return check.toDto();
    }

    @Override
    public ComparisonDefinitionDto registerDefinition(String checkCode, String checkName, String sourceAType,
                                                      String sourceBType, String toleranceType, BigDecimal toleranceValue,
                                                      String severity) {
        Optional<ComparisonDefinition> existingOpt = defRepository.findByCheckCode(checkCode);
        if (existingOpt.isPresent()) {
            ComparisonDefinition existing = existingOpt.get();
            existing.update(checkName, sourceAType, sourceBType, toleranceType, toleranceValue, severity, true);
            existing = defRepository.save(existing);
            auditService.record(AuditEntry.updated(ENTITY_COMPARISON_DEF, existing.getId(), null, "Updated definition: " + checkCode));
            return existing.toDto();
        }

        ComparisonDefinition def = new ComparisonDefinition(checkCode, checkName, sourceAType, sourceBType, toleranceType, toleranceValue, severity);
        def = defRepository.save(def);
        auditService.record(AuditEntry.created(ENTITY_COMPARISON_DEF, def.getId(), "Registered definition: " + checkCode));
        return def.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConsistencyCheckDto> findCheckById(UUID checkId) {
        return checkRepository.findById(checkId)
                .filter(c -> !c.isDeleted())
                .map(ConsistencyCheck::toDto);
    }
}
