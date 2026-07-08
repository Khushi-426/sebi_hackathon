package com.platform.registry.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.registry")
public record RegistryProperties(
        AdapterConfig mca21,
        AdapterConfig sebi,
        AdapterConfig gstn,
        AdapterConfig ecourts) {

    public record AdapterConfig(
            String url,
            String apiKey) {
    }
}
