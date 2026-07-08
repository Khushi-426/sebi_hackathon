package com.platform.analytics.api;

import java.util.UUID;

public interface AnalyticsService {

    /** Compute the current readiness score for a filing from live rule, consistency, and review data. */
    ReadinessScoreDto readiness(UUID filingId);
}
