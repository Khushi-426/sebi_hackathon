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
class GstnAdapter implements RegistryAdapter {

    private static final Logger log = LoggerFactory.getLogger(GstnAdapter.class);
    private final RestClient restClient;

    public GstnAdapter(RegistryProperties properties, RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl(properties.gstn().url())
                .defaultHeader("X-API-Key", properties.gstn().apiKey())
                .build();
    }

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
        String gstin = (String) parameters.getOrDefault("gstin", "27AABCS1234F1Z5");
        log.info("Pulling GSTN data for GSTIN: {}", gstin);

        String payload = restClient.get()
                .uri("/taxpayer/{gstin}/turnover", gstin)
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
