package com.platform.registry.internal;

import java.util.Map;
import java.util.UUID;

interface RegistryAdapter {

    String getSource();

    boolean requiresConsent();

    String getRequiredConsentScope();

    AdapterPullResult pull(UUID issuerId, Map<String, Object> parameters);

    void probeHealth();

    record AdapterPullResult(String payloadJson, String sha256Hash) {}
}
