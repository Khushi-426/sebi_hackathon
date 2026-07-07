package com.platform.ruleengine.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RuleEngineService {

    List<RuleEvaluationDto> evaluateFiling(EvaluateFilingCommand command);

    List<RuleEvaluationDto> findEvaluationsByFiling(UUID filingId);

    Optional<RuleEvaluationDto> findEvaluationByFilingAndRule(UUID filingId, UUID ruleId);
}
