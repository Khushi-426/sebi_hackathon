package com.platform.registry.api;

import java.util.UUID;

public record PullCommand(
        UUID organizationId,
        UUID filingId,
        UUID issuerId,
        String source,
        String parametersJson) {
}
