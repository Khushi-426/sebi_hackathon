package com.platform.merchantbanker.api;

import java.time.Instant;
import java.util.UUID;

public record MandateDto(
        UUID id,
        UUID merchantBankerFirmId,
        UUID issuerId,
        UUID filingId,
        String role,
        String status,
        Instant createdAt) {
}
