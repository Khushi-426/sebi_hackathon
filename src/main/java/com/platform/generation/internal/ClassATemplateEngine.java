package com.platform.generation.internal;

import com.platform.evidence.api.ExtractedFactDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic template substitution engine for Class A boilerplate sections (§3.14, §9).
 *
 * <p>Per guardrails G1 and G2, this engine computes nothing via LLMs. It scans section templates
 * for tokens of the form {@code {{fact:ENTITY_TYPE[entity_ref].field_name}}} or
 * {@code {{fact:ENTITY_TYPE.field_name}}}, resolves them against verified domain facts, and
 * binds their provenance. Any unresolvable placeholder is explicitly rendered as
 * {@code [UNVERIFIED — needs input]} to guarantee zero silent hallucinations.
 */
@Component
public class ClassATemplateEngine {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{fact:([A-Za-z0-9_]+)(?:\\[([^\\]]+)\\])?\\.([A-Za-z0-9_]+)\\}\\}");
    public static final String UNVERIFIED_MARKER = "[UNVERIFIED — needs input]";

    public record SubstitutionResult(
            String generatedContent,
            List<UUID> boundFactIds,
            boolean hasUnverifiedPlaceholders
    ) {}

    public SubstitutionResult substitute(String templateContent, List<ExtractedFactDto> availableFacts) {
        if (templateContent == null || templateContent.isEmpty()) {
            return new SubstitutionResult("", List.of(), false);
        }

        List<UUID> boundFactIds = new ArrayList<>();
        boolean hasUnverified = false;
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(templateContent);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            String entityType = matcher.group(1);
            String entityRef = matcher.group(2);
            String fieldName = matcher.group(3);

            ExtractedFactDto matchedFact = findFact(availableFacts, entityType, entityRef, fieldName);
            if (matchedFact != null) {
                if (!boundFactIds.contains(matchedFact.id())) {
                    boundFactIds.add(matchedFact.id());
                }
                String formattedValue = formatFactValue(matchedFact);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(formattedValue));
            } else {
                hasUnverified = true;
                matcher.appendReplacement(sb, Matcher.quoteReplacement(UNVERIFIED_MARKER));
            }
        }
        matcher.appendTail(sb);

        return new SubstitutionResult(sb.toString(), boundFactIds, hasUnverified);
    }

    private ExtractedFactDto findFact(List<ExtractedFactDto> facts, String entityType, String entityRef, String fieldName) {
        if (facts == null) {
            return null;
        }
        for (ExtractedFactDto fact : facts) {
            if (fact.entityType().equalsIgnoreCase(entityType)
                    && fact.fieldName().equalsIgnoreCase(fieldName)) {
                if (entityRef == null || entityRef.isEmpty()) {
                    return fact;
                }
                if (fact.entityRef() != null && fact.entityRef().equalsIgnoreCase(entityRef)) {
                    return fact;
                }
            }
        }
        return null;
    }

    private String formatFactValue(ExtractedFactDto fact) {
        if (fact.valueText() != null && !fact.valueText().trim().isEmpty()) {
            return fact.valueText().trim();
        }
        if (fact.valueNumeric() != null) {
            String num = fact.valueNumeric().stripTrailingZeros().toPlainString();
            if (fact.unit() != null && !fact.unit().trim().isEmpty()) {
                return num + " " + fact.unit().trim();
            }
            return num;
        }
        if (fact.valueDate() != null) {
            return fact.valueDate().toString();
        }
        if (fact.valueJson() != null) {
            String json = fact.valueJson().trim();
            if (json.startsWith("\"") && json.endsWith("\"") && json.length() >= 2) {
                return json.substring(1, json.length() - 1);
            }
            return json;
        }
        return UNVERIFIED_MARKER;
    }
}
