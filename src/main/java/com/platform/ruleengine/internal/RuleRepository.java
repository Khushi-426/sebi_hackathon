package com.platform.ruleengine.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface RuleRepository extends JpaRepository<Rule, UUID> {

    Optional<Rule> findFirstByRuleCodeAndExchangeScopeAndEffectiveFromLessThanEqualAndDeletedAtIsNullOrderByEffectiveFromDesc(
            String ruleCode, String exchangeScope, LocalDate asOf);

    List<Rule> findByExchangeScopeAndEffectiveFromLessThanEqualAndDeletedAtIsNull(String exchangeScope, LocalDate asOf);
}
