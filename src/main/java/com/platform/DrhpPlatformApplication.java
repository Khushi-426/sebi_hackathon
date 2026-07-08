package com.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;

/**
 * DRHP Automation Platform — modular monolith entry point.
 *
 * <p>A single Spring Boot deployable composed of strictly bounded modules (enforced by
 * Spring Modulith + ArchUnit). Business logic lives here (guardrail G6); Python AI workers
 * are stateless function executors reachable only via the RabbitMQ job contract.
 *
 * <p>The {@code api} run profile serves REST + business logic; the {@code worker} profile
 * (same codebase) consumes queues and runs scheduled jobs. See section 2.3 of the design.
 */
@SpringBootApplication
@Modulithic(systemName = "DRHP Platform")
public class DrhpPlatformApplication {

    public static void main(String[] args) {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"));
        SpringApplication.run(DrhpPlatformApplication.class, args);
    }
}
