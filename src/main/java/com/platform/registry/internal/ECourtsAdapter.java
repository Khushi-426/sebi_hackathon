package com.platform.registry.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Component
class ECourtsAdapter implements RegistryAdapter {

    private static final Logger log = LoggerFactory.getLogger(ECourtsAdapter.class);
    private final RestClient restClient;

    public ECourtsAdapter(RegistryProperties properties, RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl(properties.ecourts().url())
                .defaultHeader("X-API-Key", properties.ecourts().apiKey())
                .build();
    }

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
        String companyName = (String) parameters.getOrDefault("companyName", "SYNTHETIC SME TECHNOLOGIES PRIVATE LIMITED");
        log.info("Pulling ECourts data for company: {}", companyName);

        String payload = restClient.get()
                .uri("/litigation?partyName={name}", companyName)
                .retrieve()
                .body(String.class);

        return new AdapterPullResult(payload, sha256(payload));
    }

    @Override
    public void probeHealth() {
        restClient.get().uri("/health").retrieve().toBodilessEntity();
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
