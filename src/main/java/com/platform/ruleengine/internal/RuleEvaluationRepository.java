package com.platform.ruleengine.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface RuleEvaluationRepository extends JpaRepository<RuleEvaluation, UUID> {

    List<RuleEvaluation> findByFilingIdAndDeletedAtIsNullOrderByEvaluatedAtDesc(UUID filingId);

    Optional<RuleEvaluation> findFirstByFilingIdAndRuleIdAndDeletedAtIsNullOrderByEvaluatedAtDesc(UUID filingId, UUID ruleId);
}
