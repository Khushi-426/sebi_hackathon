package com.platform.merchantbanker.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record MerchantBankerFirmDto(
        UUID id,
        UUID organizationId,
        String firmName,
        String sebiRegistrationNo,
        LocalDate registrationValidTo,
        Instant createdAt,
        Instant updatedAt) {

    public boolean isRegistrationValidOn(LocalDate date) {
        return registrationValidTo == null || !registrationValidTo.isBefore(date);
    }
}
