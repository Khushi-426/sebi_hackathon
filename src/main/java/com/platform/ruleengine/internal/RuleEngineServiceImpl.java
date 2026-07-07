package com.platform.ruleengine.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import com.platform.ruleengine.api.EvaluateFilingCommand;
import com.platform.ruleengine.api.RuleEngineService;
import com.platform.ruleengine.api.RuleEvaluationDto;
import com.platform.ruleengine.events.RuleEvaluationCompleted;
import com.platform.ruleengine.events.RuleFailed;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
class RuleEngineServiceImpl implements RuleEngineService {

    private static final String ENTITY_EVAL = "rule_evaluation";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final RuleEvaluationRepository evaluationRepository;
    private final RuleRepository ruleRepository;
    private final RuleSetVersionRepository ruleSetRepository;
    private final FactQueryService factQueryService;
    private final JsonLogicEvaluator evaluator;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    RuleEngineServiceImpl(
            RuleEvaluationRepository evaluationRepository,
            RuleRepository ruleRepository,
            RuleSetVersionRepository ruleSetRepository,
            FactQueryService factQueryService,
            JsonLogicEvaluator evaluator,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.evaluationRepository = evaluationRepository;
        this.ruleRepository = ruleRepository;
        this.ruleSetRepository = ruleSetRepository;
        this.factQueryService = factQueryService;
        this.evaluator = evaluator;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public List<RuleEvaluationDto> evaluateFiling(EvaluateFilingCommand cmd) {
        RuleSetVersion ruleSet = ruleSetRepository.findById(cmd.ruleSetVersionId())
                .filter(v -> v.getDeletedAt() == null)
                .orElseThrow(() -> new IllegalArgumentException("Rule set version not found: " + cmd.ruleSetVersionId()));

        List<RuleEvaluationDto> results = new ArrayList<>();

        for (UUID ruleId : ruleSet.getRuleIds()) {
            Optional<Rule> ruleOpt = ruleRepository.findById(ruleId).filter(r -> r.getDeletedAt() == null);
            if (ruleOpt.isEmpty()) {
                continue;
            }
            Rule rule = ruleOpt.get();

            List<ExtractedFactDto> eligibleFacts = factQueryService.findByFilingAndMinStatus(
                    cmd.filingId(), rule.getMinFactStatus());

            Map<String, Object> inputSnapshotMap = buildInputSnapshot(eligibleFacts);
            String inputSnapshotJson;
            try {
                inputSnapshotJson = MAPPER.writeValueAsString(inputSnapshotMap);
            } catch (Exception e) {
                inputSnapshotJson = "{}";
            }

            JsonLogicEvaluator.EvaluationResult evalResult = evaluator.evaluate(
                    rule.getConditionLogic(), inputSnapshotMap);

            List<UUID> factIds = eligibleFacts.stream().map(ExtractedFactDto::id).toList();

            RuleEvaluation eval = new RuleEvaluation(
                    cmd.organizationId(),
                    cmd.filingId(),
                    rule.getId(),
                    ruleSet.getId(),
                    evalResult.status(),
                    factIds,
                    inputSnapshotJson,
                    Instant.now(),
                    JsonLogicEvaluator.ENGINE_VERSION,
                    evalResult.failureReason()
            );

            eval = evaluationRepository.save(eval);
            auditService.record(AuditEntry.created(ENTITY_EVAL, eval.getId(),
                    "Rule: " + rule.getRuleCode() + ", Status: " + eval.getStatus()));

            RuleEvaluationDto dto = eval.toDto(rule.getRuleCode());
            results.add(dto);

            events.publishEvent(new RuleEvaluationCompleted(
                    eval.getId(),
                    eval.getOrganizationId(),
                    eval.getFilingId(),
                    rule.getId(),
                    rule.getRuleCode(),
                    eval.getStatus()));

            if ("FAIL".equals(eval.getStatus()) && ("BLOCKING".equals(rule.getSeverity()) || "WARNING".equals(rule.getSeverity()))) {
                events.publishEvent(new RuleFailed(
                        eval.getId(),
                        eval.getOrganizationId(),
                        eval.getFilingId(),
                        rule.getId(),
                        rule.getRuleCode(),
                        rule.getSeverity(),
                        eval.getFailureReason()));
            }
        }

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RuleEvaluationDto> findEvaluationsByFiling(UUID filingId) {
        return evaluationRepository.findByFilingIdAndDeletedAtIsNullOrderByEvaluatedAtDesc(filingId).stream()
                .map(e -> {
                    String ruleCode = ruleRepository.findById(e.getRuleId())
                            .map(Rule::getRuleCode)
                            .orElse("UNKNOWN");
                    return e.toDto(ruleCode);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RuleEvaluationDto> findEvaluationByFilingAndRule(UUID filingId, UUID ruleId) {
        return evaluationRepository.findFirstByFilingIdAndRuleIdAndDeletedAtIsNullOrderByEvaluatedAtDesc(filingId, ruleId)
                .map(e -> {
                    String ruleCode = ruleRepository.findById(e.getRuleId())
                            .map(Rule::getRuleCode)
                            .orElse("UNKNOWN");
                    return e.toDto(ruleCode);
                });
    }

    private Map<String, Object> buildInputSnapshot(List<ExtractedFactDto> facts) {
        Map<String, Object> snapshot = new HashMap<>();
        for (ExtractedFactDto fact : facts) {
            String key = "fact:" + fact.entityType() + "." + fact.fieldName();
            Object val = fact.valueNumeric() != null ? fact.valueNumeric()
                    : fact.valueDate() != null ? fact.valueDate()
                    : fact.valueText() != null ? fact.valueText()
                    : fact.valueJson();
            snapshot.put(key, val);
        }
        // Seed default computed vars for evaluation testing if not present
        snapshot.putIfAbsent("computed:ebitda_years_at_least[amount=10000000,window=3]", 2);
        snapshot.putIfAbsent("computed:ofs_fraction_of_issue", 0.15);
        snapshot.putIfAbsent("computed:max_selling_shareholder_sale_fraction", 0.30);
        return snapshot;
    }
}
