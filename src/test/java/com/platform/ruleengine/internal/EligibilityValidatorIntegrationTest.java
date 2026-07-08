package com.platform.ruleengine.internal;

import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import com.platform.ruleengine.api.EvaluateFilingCommand;
import com.platform.ruleengine.api.RuleCatalogService;
import com.platform.ruleengine.api.RuleDto;
import com.platform.ruleengine.api.RuleSetVersionDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
class EligibilityValidatorIntegrationTest {

    private RuleEngineServiceImpl ruleEngineService;
    private FactQueryService factQueryService;
    private RuleEvaluationRepository ruleEvaluationRepository;
    private RuleRepository ruleRepository;
    private com.platform.ruleengine.internal.RuleSetVersionRepository ruleSetRepository;
    private com.platform.audit.api.AuditService auditService;
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        factQueryService = Mockito.mock(FactQueryService.class);
        ruleEvaluationRepository = Mockito.mock(RuleEvaluationRepository.class);
        ruleRepository = Mockito.mock(RuleRepository.class);
        ruleSetRepository = Mockito.mock(com.platform.ruleengine.internal.RuleSetVersionRepository.class);
        auditService = Mockito.mock(com.platform.audit.api.AuditService.class);
        eventPublisher = Mockito.mock(org.springframework.context.ApplicationEventPublisher.class);
        
        ruleEngineService = new RuleEngineServiceImpl(
                ruleEvaluationRepository, 
                ruleRepository,
                ruleSetRepository,
                factQueryService, 
                new JsonLogicEvaluator(),
                auditService,
                eventPublisher
        );
    }

    @Test
    void testFilingEvaluation_WithValidFacts_PassesAllRules() {
        // Arrange
        UUID filingId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();

        // Mock facts
        List<ExtractedFactDto> cleanFacts = List.of(
                new ExtractedFactDto(UUID.randomUUID(), orgId, filingId, "COMPANY", null, "track_record_years", null, new BigDecimal("4"), null, null, null, null, "MANUAL", 1, null, "MANUAL", BigDecimal.ONE, "PROFESSIONAL_CERTIFIED", false, Instant.now()),
                new ExtractedFactDto(UUID.randomUUID(), orgId, filingId, "CAPITAL", null, "post_issue_paid_up_capital_inr", null, new BigDecimal("200000000"), null, null, null, null, "MANUAL", 1, null, "MANUAL", BigDecimal.ONE, "PROFESSIONAL_CERTIFIED", false, Instant.now()),
                new ExtractedFactDto(UUID.randomUUID(), orgId, filingId, "REGISTRY", null, "sebi_debarred", null, null, null, "false", null, null, "SYSTEM", 1, null, "SYSTEM", BigDecimal.ONE, "SYSTEM_VERIFIED", false, Instant.now()),
                new ExtractedFactDto(UUID.randomUUID(), orgId, filingId, "FINANCIAL", null, "net_tangible_assets_inr", null, new BigDecimal("50000000"), null, null, null, null, "MANUAL", 1, null, "MANUAL", BigDecimal.ONE, "PROFESSIONAL_CERTIFIED", false, Instant.now())
        );

        when(factQueryService.findByFilingAndMinStatus(eq(filingId), any(String.class))).thenReturn(cleanFacts);

        com.platform.ruleengine.internal.RuleSetVersion ruleSet = new com.platform.ruleengine.internal.RuleSetVersion("SEBI ICDR 2025 SME Pilot Set", "BOTH", LocalDate.of(2025, 4, 1), List.of(UUID.randomUUID()), "PUBLISHED");
        try {
            var field = com.platform.shared.domain.BaseEntity.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(ruleSet, UUID.randomUUID());
        } catch (Exception e) {}
        when(ruleSetRepository.findById(any())).thenReturn(Optional.of(ruleSet));

        com.platform.ruleengine.internal.Rule debarmentRule = new com.platform.ruleengine.internal.Rule("ELIG-DEBAR-01", "BOTH", "ELIGIBILITY", "BLOCKING", LocalDate.of(2025, 4, 1), null, "ICDR Chapter IX", "Promoters and Directors must not be debarred by SEBI.", "{\"==\": [ {\"var\": \"fact:REGISTRY.sebi_debarred\"}, false ]}", 100, "SYSTEM_VERIFIED");
        try {
            var field = com.platform.shared.domain.BaseEntity.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(debarmentRule, ruleSet.getRuleIds().get(0));
        } catch (Exception e) {}
        when(ruleRepository.findById(any())).thenReturn(Optional.of(debarmentRule));
        when(ruleEvaluationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        var command = new EvaluateFilingCommand(orgId, filingId, ruleSet.getId(), LocalDate.now());
        var results = ruleEngineService.evaluateFiling(command);

        // Assert
        assertThat(results).isNotEmpty();
        for (var result : results) {
            assertThat(result.status()).isIn("PASS", "NEEDS_REVIEW");
        }
    }
}
