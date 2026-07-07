package com.platform.ruleengine.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RuleCatalogService {

    RuleDto createRule(RuleDto rule);

    Optional<RuleDto> findRuleByCodeAndDate(String ruleCode, String exchangeScope, LocalDate asOf);

    List<RuleDto> findEffectiveRules(String exchangeScope, LocalDate asOf);

    RuleSetVersionDto createRuleSetVersion(String name, String exchangeScope, LocalDate effectiveDate, List<UUID> ruleIds);

    RuleSetVersionDto publishRuleSetVersion(UUID ruleSetVersionId, UUID publishedBy);

    Optional<RuleSetVersionDto> findRuleSetVersion(UUID id);

    Optional<RuleSetVersionDto> findLatestPublishedRuleSet(String exchangeScope, LocalDate asOf);
}
