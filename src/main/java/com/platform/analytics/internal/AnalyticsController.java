package com.platform.analytics.internal;

import com.platform.analytics.api.AnalyticsService;
import com.platform.analytics.api.ReadinessScoreDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code /api/v1/analytics/**} — read-only readiness and quality projections. */
@RestController
@RequestMapping("/api/v1/analytics")
class AnalyticsController {

    private final AnalyticsService analyticsService;

    AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Operation(summary = "Get Readiness", description = "Calculates the readiness score of a filing.")
    @GetMapping("/filings/{filingId}/readiness")
    ReadinessScoreDto readiness(@PathVariable UUID filingId) {
        return analyticsService.readiness(filingId);
    }
}
