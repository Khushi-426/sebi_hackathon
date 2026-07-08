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
class SeBiListAdapter implements RegistryAdapter {

    private static final Logger log = LoggerFactory.getLogger(SeBiListAdapter.class);
    private final RestClient restClient;

    public SeBiListAdapter(RegistryProperties properties, RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl(properties.sebi().url())
                .defaultHeader("X-API-Key", properties.sebi().apiKey())
                .build();
    }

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
        String pan = (String) parameters.getOrDefault("pan", "ABCDE1234F");
        log.info("Pulling SEBI Debarred list for PAN: {}", pan);

        String payload = restClient.get()
                .uri("/debarred?pan={pan}", pan)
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
