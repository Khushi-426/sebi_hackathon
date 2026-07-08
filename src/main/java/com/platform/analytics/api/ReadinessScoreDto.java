package com.platform.analytics.api;

import java.util.UUID;

/**
 * A filing's readiness rollup (§3.21). {@code score} is a 0..1 weighted blend of the three component
 * rates; the component fields are surfaced so the portal can show <i>why</i> a filing is not ready.
 */
public record ReadinessScoreDto(
        UUID filingId,
        double score,
        double rulePassRate,
        int rulesEvaluated,
        double consistencyResolutionRate,
        int consistencyChecks,
        double reviewCompletionRate,
        int openExceptions) {
}
