package com.platform.registry.internal;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Component
class GstnAdapter implements RegistryAdapter {

    @Override
    public String getSource() {
        return "GSTN";
    }

    @Override
    public boolean requiresConsent() {
        return true;
    }

    @Override
    public String getRequiredConsentScope() {
        return "GSTN_TURNOVER";
    }

    @Override
    public AdapterPullResult pull(UUID issuerId, Map<String, Object> parameters) {
        // Simulates integration with GSP/ASP via user consent per design §3.10
        String payload = """
                {
                  "source": "GSTN",
                  "gstin": "27AABCS1234F1Z5",
                  "annualTurnover": {
                    "FY2023-24": 125000000.00,
                    "FY2022-23": 98000000.00
                  },
                  "returnFilingStatus": "Regular"
                }
                """;
        return new AdapterPullResult(payload, sha256(payload));
    }

    @Override
    public void probeHealth() {
        // Probe GSP endpoint
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not supported", e);
        }
    }
}
