package com.platform.analytics.internal;

import com.platform.analytics.api.AnalyticsService;
import com.platform.analytics.api.ReadinessScoreDto;
import com.platform.consistency.api.ConsistencyCheckDto;
import com.platform.consistency.api.ConsistencyService;
import com.platform.review.api.ReviewExceptionDto;
import com.platform.review.api.ReviewService;
import com.platform.ruleengine.api.RuleEngineService;
import com.platform.ruleengine.api.RuleEvaluationDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Derives readiness purely from other modules' public reads — analytics owns no tables (§3.21).
 * Weights: rule pass-rate 0.4, consistency resolution 0.3, review completion 0.3.
 */
@Service
@Transactional(readOnly = true)
class AnalyticsServiceImpl implements AnalyticsService {

    private static final double W_RULES = 0.4;
    private static final double W_CONSISTENCY = 0.3;
    private static final double W_REVIEW = 0.3;

    private final RuleEngineService ruleEngineService;
    private final ConsistencyService consistencyService;
    private final ReviewService reviewService;

    AnalyticsServiceImpl(RuleEngineService ruleEngineService,
                         ConsistencyService consistencyService,
                         ReviewService reviewService) {
        this.ruleEngineService = ruleEngineService;
        this.consistencyService = consistencyService;
        this.reviewService = reviewService;
    }

    @Override
    public ReadinessScoreDto readiness(UUID filingId) {
        List<RuleEvaluationDto> evaluations = ruleEngineService.findEvaluationsByFiling(filingId);
        int rulesEvaluated = evaluations.size();
        long rulesPassed = evaluations.stream().filter(e -> "PASS".equalsIgnoreCase(e.status())).count();
        double rulePassRate = rulesEvaluated == 0 ? 1.0 : (double) rulesPassed / rulesEvaluated;

        List<ConsistencyCheckDto> checks = consistencyService.findChecksByFiling(filingId);
        int consistencyChecks = checks.size();
        long checksResolved = checks.stream().filter(c -> isResolved(c.status())).count();
        double consistencyResolutionRate = consistencyChecks == 0 ? 1.0 : (double) checksResolved / consistencyChecks;

        List<ReviewExceptionDto> allExceptions = reviewService.findExceptionsByFiling(filingId, null);
        List<ReviewExceptionDto> openExceptions = reviewService.findExceptionsByFiling(filingId, "OPEN");
        int total = allExceptions.size();
        int open = openExceptions.size();
        double reviewCompletionRate = total == 0 ? 1.0 : (double) (total - open) / total;

        double score = W_RULES * rulePassRate
                + W_CONSISTENCY * consistencyResolutionRate
                + W_REVIEW * reviewCompletionRate;

        return new ReadinessScoreDto(filingId, round(score), round(rulePassRate), rulesEvaluated,
                round(consistencyResolutionRate), consistencyChecks, round(reviewCompletionRate), open);
    }

    private static boolean isResolved(String status) {
        return status != null
                && !"RAISED".equalsIgnoreCase(status)
                && !"OPEN".equalsIgnoreCase(status)
                && !"FLAGGED".equalsIgnoreCase(status);
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
