package com.platform.verification.internal;

import com.platform.evidence.api.ExtractedFactDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class G4VerificationEngineTest {

    private final G4VerificationEngine engine = new G4VerificationEngine();

    @Test
    void verifiesCleanSectionWithNoClaims() {
        UUID orgId = UUID.randomUUID();
        UUID runId = UUID.randomUUID();
        String content = "The Company is incorporated in India and conducts business in the technology sector.";

        G4VerificationEngine.VerificationResult res = engine.verify(orgId, runId, content, List.of());
        assertThat(res.failedClaims()).isEqualTo(0);
        assertThat(res.passedClaims()).isEqualTo(1);
        assertThat(res.claimChecks().get(0).getStatus()).isEqualTo("PASSED");
    }

    @Test
    void failsVerificationOnUnverifiedPlaceholder() {
        UUID orgId = UUID.randomUUID();
        UUID runId = UUID.randomUUID();
        String content = "The total revenue for FY2026 is [UNVERIFIED — needs input] which represents strong growth.";

        G4VerificationEngine.VerificationResult res = engine.verify(orgId, runId, content, List.of());
        assertThat(res.failedClaims()).isEqualTo(1);
        assertThat(res.claimChecks().stream().anyMatch(c -> c.getStatus().equals("UNRESOLVED") && c.getClaimText().equals("[UNVERIFIED — needs input]"))).isTrue();
    }

    @Test
    void verifiesNumericalClaimsMatchingBoundFactsWithCroreConversion() {
        UUID orgId = UUID.randomUUID();
        UUID runId = UUID.randomUUID();
        UUID factId = UUID.randomUUID();

        // Stored fact value in absolute INR: 500000000 (50 crore)
        ExtractedFactDto fact = new ExtractedFactDto(
                factId, orgId, UUID.randomUUID(), "FILING", null, "revenue",
                null, new BigDecimal("500000000"), null, null, "INR",
                null, "UPLOAD", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        String content = "The total revenue of the Issuer during the year was 50 crore INR.";

        G4VerificationEngine.VerificationResult res = engine.verify(orgId, runId, content, List.of(fact));
        assertThat(res.failedClaims()).isEqualTo(0);
        assertThat(res.passedClaims()).isEqualTo(1);
        assertThat(res.claimChecks().get(0).getMatchedFactId()).isEqualTo(factId);
        assertThat(res.claimChecks().get(0).getNormalizationApplied()).isEqualTo("CRORE_TO_ABSOLUTE");
    }

    @Test
    void flagsUnresolvedNumericalClaimWhenNoFactMatches() {
        UUID orgId = UUID.randomUUID();
        UUID runId = UUID.randomUUID();

        ExtractedFactDto fact = new ExtractedFactDto(
                UUID.randomUUID(), orgId, UUID.randomUUID(), "FILING", null, "revenue",
                null, new BigDecimal("100000"), null, null, "INR",
                null, "UPLOAD", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        String content = "The company reported profit of 99,99,999 INR in the quarter.";

        G4VerificationEngine.VerificationResult res = engine.verify(orgId, runId, content, List.of(fact));
        assertThat(res.failedClaims()).isGreaterThan(0);
        assertThat(res.claimChecks().stream().anyMatch(c -> c.getStatus().equals("UNRESOLVED") && c.getClaimText().contains("99,99,999"))).isTrue();
    }
}
