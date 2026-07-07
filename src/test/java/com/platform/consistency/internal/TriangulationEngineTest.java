package com.platform.consistency.internal;

import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import com.platform.registry.api.RegistryService;
import com.platform.registry.api.RegistrySnapshotDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class TriangulationEngineTest {

    private FactQueryService factQueryService;
    private RegistryService registryService;
    private TriangulationEngine engine;

    @BeforeEach
    void setUp() {
        factQueryService = Mockito.mock(FactQueryService.class);
        registryService = Mockito.mock(RegistryService.class);
        engine = new TriangulationEngine(factQueryService, registryService);
    }

    @Test
    void evaluatesDebtTriangulationBreach() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID factId = UUID.randomUUID();
        UUID snapshotId = UUID.randomUUID();

        ExtractedFactDto debtFact = new ExtractedFactDto(
                factId, orgId, filingId, "ISSUER", null, "total_debt",
                null, new BigDecimal("1000000.00"), null, null, "INR",
                null, "FINANCIAL_STATEMENT", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        RegistrySnapshotDto snapshot = new RegistrySnapshotDto(
                snapshotId, orgId, filingId, UUID.randomUUID(), "MCA21_CHARGES",
                Instant.now(), "s3/key", "hash", "{\"total_charges\": \"1500000.00\"}", "ACTIVE", Instant.now()
        );

        when(factQueryService.findByFiling(filingId)).thenReturn(List.of(debtFact));
        when(registryService.findSnapshotsByFiling(filingId)).thenReturn(List.of(snapshot));

        ComparisonDefinition def = new ComparisonDefinition(
                "DEBT_TRIANGULATION", "Debt vs MCA", "FINANCIAL_STATEMENT", "MCA21_CHARGES",
                "PERCENTAGE", new BigDecimal("5.0000"), "BLOCKING"
        );

        List<ConsistencyCheck> checks = engine.evaluate(orgId, filingId, List.of(def));
        assertThat(checks).hasSize(1);
        assertThat(checks.get(0).getCheckCode()).isEqualTo("DEBT_TRIANGULATION");
        assertThat(checks.get(0).getSourceAValue()).isEqualTo("1000000.00");
        assertThat(checks.get(0).getSourceBValue()).isEqualTo("1500000.00");
        assertThat(checks.get(0).getDeltaValue()).isEqualTo(new BigDecimal("500000.00"));
    }

    @Test
    void evaluatesLitigationTriangulationBreach() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();

        ExtractedFactDto litFact = new ExtractedFactDto(
                UUID.randomUUID(), orgId, filingId, "ISSUER", null, "litigation_count",
                null, BigDecimal.ZERO, null, null, "COUNT",
                null, "QUESTIONNAIRE", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        RegistrySnapshotDto snapshot = new RegistrySnapshotDto(
                UUID.randomUUID(), orgId, filingId, UUID.randomUUID(), "ECOURTS_REGISTRY",
                Instant.now(), "s3/key", "hash", "{\"active_cases\": \"2\"}", "ACTIVE", Instant.now()
        );

        when(factQueryService.findByFiling(filingId)).thenReturn(List.of(litFact));
        when(registryService.findSnapshotsByFiling(filingId)).thenReturn(List.of(snapshot));

        ComparisonDefinition def = new ComparisonDefinition(
                "LITIGATION_TRIANGULATION", "Litigation vs ECourts", "QUESTIONNAIRE", "ECOURTS",
                "EXACT_MATCH", BigDecimal.ZERO, "BLOCKING"
        );

        List<ConsistencyCheck> checks = engine.evaluate(orgId, filingId, List.of(def));
        assertThat(checks).hasSize(1);
        assertThat(checks.get(0).getCheckCode()).isEqualTo("LITIGATION_TRIANGULATION");
        assertThat(checks.get(0).getSourceBValue()).isEqualTo("2");
    }

    @Test
    void ignoresInactiveDefinitions() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();

        ComparisonDefinition def = new ComparisonDefinition(
                "DEBT_TRIANGULATION", "Debt vs MCA", "FINANCIAL_STATEMENT", "MCA21_CHARGES",
                "PERCENTAGE", new BigDecimal("5.0000"), "BLOCKING"
        );
        def.update("Debt vs MCA", "FINANCIAL_STATEMENT", "MCA21_CHARGES", "PERCENTAGE", new BigDecimal("5.0000"), "BLOCKING", false);

        List<ConsistencyCheck> checks = engine.evaluate(orgId, filingId, List.of(def));
        assertThat(checks).isEmpty();
    }
}
