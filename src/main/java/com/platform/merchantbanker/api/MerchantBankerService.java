package com.platform.merchantbanker.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MerchantBankerService {

    MerchantBankerFirmDto registerFirm(UUID organizationId, String firmName,
                                       String sebiRegistrationNo, LocalDate registrationValidTo);

    Optional<MerchantBankerFirmDto> findFirm(UUID firmId);

    /** @throws IllegalArgumentException if the firm does not exist */
    MerchantBankerFirmDto requireFirm(UUID firmId);

    /** True iff the firm's SEBI registration is valid as of {@code date} — gates new filing creation. */
    boolean isRegistrationValid(UUID firmId, LocalDate date);

    MandateDto createMandate(UUID firmId, UUID issuerId, UUID filingId, String role);

    List<MandateDto> mandatesForFirm(UUID firmId);
}
