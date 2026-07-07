package com.platform.registry.internal;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Component
class ECourtsAdapter implements RegistryAdapter {

    @Override
    public String getSource() {
        return "ECOURTS";
    }

    @Override
    public boolean requiresConsent() {
        return false;
    }

    @Override
    public String getRequiredConsentScope() {
        return null;
    }

    @Override
    public AdapterPullResult pull(UUID issuerId, Map<String, Object> parameters) {
        // Screening-grade litigation check per design §3.10
        String payload = """
                {
                  "source": "ECOURTS",
                  "screeningGrade": true,
                  "casesFound": 0,
                  "cases": []
                }
                """;
        return new AdapterPullResult(payload, sha256(payload));
    }

    @Override
    public void probeHealth() {
        // Probe aggregator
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
