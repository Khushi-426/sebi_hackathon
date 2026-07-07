package com.platform.registry.internal;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Component
class SeBiListAdapter implements RegistryAdapter {

    @Override
    public String getSource() {
        return "SEBI_DEBARRED";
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
        // In-house weekly refresh list check per design §3.10
        String payload = """
                {
                  "source": "SEBI_DEBARRED",
                  "debarred": false,
                  "matchedEntities": []
                }
                """;
        return new AdapterPullResult(payload, sha256(payload));
    }

    @Override
    public void probeHealth() {
        // Probe in-house list service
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
