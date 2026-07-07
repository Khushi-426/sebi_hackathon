package com.platform.capitalstructure.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RecordEventCommand(
        UUID organizationId,
        UUID filingId,
        LocalDate eventDate,
        String eventType,
        String instrument,
        long quantity,
        BigDecimal faceValue,
        BigDecimal issuePrice,
        String considerationType,
        UUID allotteePartyId,
        String allotteeName,
        List<UUID> sourceFactIds) {
}
