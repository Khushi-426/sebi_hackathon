package com.platform.generation.internal;

import com.platform.evidence.api.ExtractedFactDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ClassATemplateEngineTest {

    private final ClassATemplateEngine engine = new ClassATemplateEngine();

    @Test
    void substitutesFactsAndCollectsBoundIds() {
        UUID fact1Id = UUID.randomUUID();
        UUID fact2Id = UUID.randomUUID();
        UUID fact3Id = UUID.randomUUID();

        ExtractedFactDto companyName = new ExtractedFactDto(
                fact1Id, UUID.randomUUID(), UUID.randomUUID(), "ISSUER", null, "company_name",
                null, null, null, "Acme Corp Ltd", null,
                null, "UPLOAD", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        ExtractedFactDto issueSize = new ExtractedFactDto(
                fact2Id, UUID.randomUUID(), UUID.randomUUID(), "FILING", null, "issue_size_inr",
                null, new BigDecimal("500000000.00"), null, null, "INR",
                null, "UPLOAD", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        ExtractedFactDto mdName = new ExtractedFactDto(
                fact3Id, UUID.randomUUID(), UUID.randomUUID(), "DIRECTOR", "MD", "name",
                null, null, null, "Jane Doe", null,
                null, "UPLOAD", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        String template = "Welcome to {{fact:ISSUER.company_name}}. Issue size is {{fact:FILING.issue_size_inr}}. Managing Director: {{fact:DIRECTOR[MD].name}}.";

        ClassATemplateEngine.SubstitutionResult result = engine.substitute(template, List.of(companyName, issueSize, mdName));

        assertThat(result.generatedContent()).isEqualTo("Welcome to Acme Corp Ltd. Issue size is 500000000 INR. Managing Director: Jane Doe.");
        assertThat(result.boundFactIds()).containsExactlyInAnyOrder(fact1Id, fact2Id, fact3Id);
        assertThat(result.hasUnverifiedPlaceholders()).isFalse();
    }

    @Test
    void handlesMissingFactsWithUnverifiedMarker() {
        UUID fact1Id = UUID.randomUUID();

        ExtractedFactDto companyName = new ExtractedFactDto(
                fact1Id, UUID.randomUUID(), UUID.randomUUID(), "ISSUER", null, "company_name",
                null, null, null, "Acme Corp Ltd", null,
                null, "UPLOAD", null, null, null, BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        String template = "Company: {{fact:ISSUER.company_name}}, Offer Size: {{fact:FILING.offer_size}}.";

        ClassATemplateEngine.SubstitutionResult result = engine.substitute(template, List.of(companyName));

        assertThat(result.generatedContent()).isEqualTo("Company: Acme Corp Ltd, Offer Size: [UNVERIFIED — needs input].");
        assertThat(result.boundFactIds()).containsExactly(fact1Id);
        assertThat(result.hasUnverifiedPlaceholders()).isTrue();
    }
}
