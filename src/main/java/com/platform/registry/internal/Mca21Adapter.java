package com.platform.registry.internal;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Component
class Mca21Adapter implements RegistryAdapter {

    @Override
    public String getSource() {
        return "MCA21";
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
        // Simulates integration with licensed provider (Probe42/Karza/Tofler per design §3.10)
        String payload = """
                {
                  "source": "MCA21",
                  "companyMaster": {
                    "cin": "U72900MH2020PTC123456",
                    "companyName": "SYNTHETIC SME TECHNOLOGIES PRIVATE LIMITED",
                    "dateOfIncorporation": "2020-04-15",
                    "paidUpCapital": 50000000.00,
                    "status": "Active"
                  },
                  "directors": [
                    { "din": "01234567", "name": "RAJESH SHARMA", "designation": "Managing Director" },
                    { "din": "07654321", "name": "ANITA VERMA", "designation": "Director" }
                  ],
                  "charges": []
                }
                """;
        return new AdapterPullResult(payload, sha256(payload));
    }

    @Override
    public void probeHealth() {
        // Probe provider API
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
