package com.platform.ruleengine.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.ruleengine.api.RuleCatalogService;
import com.platform.ruleengine.api.RuleDto;
import com.platform.ruleengine.api.RuleSetVersionDto;
import com.platform.ruleengine.events.RuleSetPublished;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
class RuleCatalogServiceImpl implements RuleCatalogService {

    private static final String ENTITY_RULE = "rule";
    private static final String ENTITY_RULE_SET = "rule_set_version";

    private final RuleRepository ruleRepository;
    private final RuleSetVersionRepository ruleSetRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    RuleCatalogServiceImpl(
            RuleRepository ruleRepository,
            RuleSetVersionRepository ruleSetRepository,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.ruleRepository = ruleRepository;
        this.ruleSetRepository = ruleSetRepository;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public RuleDto createRule(RuleDto dto) {
        Rule rule = new Rule(
                dto.ruleCode(),
                dto.exchangeScope(),
                dto.category(),
                dto.severity(),
                dto.effectiveFrom(),
                dto.effectiveTo(),
                dto.citation(),
                dto.requirementText(),
                dto.conditionLogic(),
                dto.priority(),
                dto.minFactStatus()
        );

        rule = ruleRepository.save(rule);
        auditService.record(AuditEntry.created(ENTITY_RULE, rule.getId(), "Rule code: " + rule.getRuleCode()));
        return rule.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RuleDto> findRuleByCodeAndDate(String ruleCode, String exchangeScope, LocalDate asOf) {
        return ruleRepository.findFirstByRuleCodeAndExchangeScopeAndEffectiveFromLessThanEqualAndDeletedAtIsNullOrderByEffectiveFromDesc(
                ruleCode, exchangeScope, asOf).map(Rule::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RuleDto> findEffectiveRules(String exchangeScope, LocalDate asOf) {
        return ruleRepository.findByExchangeScopeAndEffectiveFromLessThanEqualAndDeletedAtIsNull(exchangeScope, asOf)
                .stream()
                .filter(r -> r.getEffectiveTo() == null || !r.getEffectiveTo().isBefore(asOf))
                .map(Rule::toDto)
                .toList();
    }

    @Override
    @Transactional
    public RuleSetVersionDto createRuleSetVersion(String name, String exchangeScope, LocalDate effectiveDate, List<UUID> ruleIds) {
        RuleSetVersion version = new RuleSetVersion(name, exchangeScope, effectiveDate, ruleIds, "DRAFT");
        version = ruleSetRepository.save(version);
        auditService.record(AuditEntry.created(ENTITY_RULE_SET, version.getId(), "Rule set: " + name));
        return version.toDto();
    }

    @Override
    @Transactional
    public RuleSetVersionDto publishRuleSetVersion(UUID ruleSetVersionId, UUID publishedBy) {
        RuleSetVersion version = ruleSetRepository.findById(ruleSetVersionId)
                .filter(v -> v.getDeletedAt() == null)
                .orElseThrow(() -> new IllegalArgumentException("Rule set version not found: " + ruleSetVersionId));

        version.setStatus("PUBLISHED");
        version.setPublishedBy(publishedBy);
        version.setPublishedAt(Instant.now());
        ruleSetRepository.save(version);

        auditService.record(AuditEntry.transition(ENTITY_RULE_SET, version.getId(), "Published by " + publishedBy));
        events.publishEvent(new RuleSetPublished(
                version.getId(),
                version.getName(),
                version.getExchangeScope(),
                version.getEffectiveDate()));

        return version.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RuleSetVersionDto> findRuleSetVersion(UUID id) {
        return ruleSetRepository.findById(id)
                .filter(v -> v.getDeletedAt() == null)
                .map(RuleSetVersion::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RuleSetVersionDto> findLatestPublishedRuleSet(String exchangeScope, LocalDate asOf) {
        return ruleSetRepository.findFirstByExchangeScopeAndStatusAndEffectiveDateLessThanEqualAndDeletedAtIsNullOrderByEffectiveDateDesc(
                exchangeScope, "PUBLISHED", asOf).map(RuleSetVersion::toDto);
    }
}
