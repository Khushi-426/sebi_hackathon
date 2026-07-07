package com.platform.verification.internal;

import com.platform.evidence.api.ExtractedFactDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic Java G4 Verification Gate (§3.15, §0).
 * Enforces Guardrails G2, G4, and G6: no LLM is involved in claim resolution or verification scoring.
 */
@Component
class G4VerificationEngine {

    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\b\\d+(?:,\\d+)*(?:\\.\\d+)?\\b(?:\\s*(?:crore|crores|lakh|lakhs|%))?)", Pattern.CASE_INSENSITIVE);
    private static final String UNVERIFIED_TOKEN = "[UNVERIFIED — needs input]";

    public VerificationResult verify(UUID organizationId, UUID verificationRunId, String content, List<ExtractedFactDto> boundFacts) {
        List<ClaimCheck> checks = new ArrayList<>();
        int totalClaims = 0;
        int passedClaims = 0;
        int failedClaims = 0;

        // 1. Check for explicit unverified placeholders per G1
        if (content != null && content.contains(UNVERIFIED_TOKEN)) {
            totalClaims++;
            failedClaims++;
            checks.add(new ClaimCheck(
                    organizationId,
                    verificationRunId,
                    UNVERIFIED_TOKEN,
                    "TERM",
                    UNVERIFIED_TOKEN,
                    null,
                    null,
                    "NONE",
                    "UNRESOLVED",
                    "Section contains unverified placeholder tokens from missing facts."
            ));
        }

        // 2. Scan and verify numerical claims against bound facts
        if (content != null) {
            Matcher matcher = NUMBER_PATTERN.matcher(content);
            while (matcher.find()) {
                String rawClaim = matcher.group(1).trim();
                // Skip trivial years or single digits if they are formatting/section numbers
                if (rawClaim.length() <= 2 || (rawClaim.length() == 4 && rawClaim.startsWith("20") && !rawClaim.contains("."))) {
                    continue;
                }

                totalClaims++;
                NormalizedValue normalized = normalizeValue(rawClaim);
                ExtractedFactDto matchedFact = matchAgainstFacts(normalized, boundFacts);

                if (matchedFact != null) {
                    passedClaims++;
                    checks.add(new ClaimCheck(
                            organizationId,
                            verificationRunId,
                            rawClaim,
                            "NUMBER",
                            normalized.value().toString(),
                            matchedFact.id(),
                            matchedFact.valueNumeric() != null ? matchedFact.valueNumeric().toString() : matchedFact.valueText(),
                            normalized.unitApplied(),
                            "PASSED",
                            null
                    ));
                } else {
                    failedClaims++;
                    checks.add(new ClaimCheck(
                            organizationId,
                            verificationRunId,
                            rawClaim,
                            "NUMBER",
                            normalized.value().toString(),
                            null,
                            null,
                            normalized.unitApplied(),
                            "UNRESOLVED",
                            "Numerical claim '" + rawClaim + "' could not be traced to any bound evidence fact."
                    ));
                }
            }
        }

        // If no explicit claims found and no placeholders, we emit a default clean check
        if (totalClaims == 0) {
            totalClaims = 1;
            passedClaims = 1;
            checks.add(new ClaimCheck(
                    organizationId,
                    verificationRunId,
                    "No numeric/date assertions required verification",
                    "TERM",
                    "N/A",
                    null,
                    "N/A",
                    "NONE",
                    "PASSED",
                    null
            ));
        }

        return new VerificationResult(totalClaims, passedClaims, failedClaims, checks);
    }

    private NormalizedValue normalizeValue(String raw) {
        String clean = raw.replaceAll(",", "").trim();
        String lower = clean.toLowerCase();
        BigDecimal val;
        String unit = "ABSOLUTE";

        try {
            if (lower.endsWith("crores") || lower.endsWith("crore")) {
                unit = "CRORE_TO_ABSOLUTE";
                String numStr = lower.replaceAll("crores?", "").trim();
                val = new BigDecimal(numStr).multiply(new BigDecimal("10000000"));
            } else if (lower.endsWith("lakhs") || lower.endsWith("lakh")) {
                unit = "LAKH_TO_ABSOLUTE";
                String numStr = lower.replaceAll("lakhs?", "").trim();
                val = new BigDecimal(numStr).multiply(new BigDecimal("100000"));
            } else if (lower.endsWith("%")) {
                unit = "PERCENTAGE";
                String numStr = lower.replace("%", "").trim();
                val = new BigDecimal(numStr);
            } else {
                val = new BigDecimal(clean);
            }
            return new NormalizedValue(val, unit);
        } catch (Exception e) {
            return new NormalizedValue(BigDecimal.ZERO, "FAILED_PARSE");
        }
    }

    private ExtractedFactDto matchAgainstFacts(NormalizedValue claimVal, List<ExtractedFactDto> boundFacts) {
        if ("FAILED_PARSE".equals(claimVal.unitApplied())) {
            return null;
        }

        for (ExtractedFactDto fact : boundFacts) {
            if (fact.valueNumeric() != null) {
                if (fact.valueNumeric().compareTo(claimVal.value()) == 0) {
                    return fact;
                }
                // Also check if fact itself was stored in crores and claim in absolute, or vice versa
                if ("CRORE_TO_ABSOLUTE".equals(claimVal.unitApplied()) &&
                        fact.valueNumeric().multiply(new BigDecimal("10000000")).compareTo(claimVal.value()) == 0) {
                    return fact;
                }
            } else if (fact.valueText() != null) {
                String factClean = fact.valueText().replaceAll(",", "").trim();
                if (factClean.equalsIgnoreCase(claimVal.value().toString()) || factClean.equalsIgnoreCase(claimVal.value().stripTrailingZeros().toPlainString())) {
                    return fact;
                }
            }
        }
        return null;
    }

    record NormalizedValue(BigDecimal value, String unitApplied) {}

    record VerificationResult(int totalClaims, int passedClaims, int failedClaims, List<ClaimCheck> claimChecks) {}
}
