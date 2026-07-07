package com.platform.registry.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsentService {

    ConsentRecordDto grant(GrantConsentCommand command);

    void revoke(UUID consentId, UUID revokedBy);

    boolean isConsentActive(UUID issuerId, String scope);

    Optional<ConsentRecordDto> findActiveConsent(UUID issuerId, String scope);

    List<ConsentRecordDto> findConsentsByIssuer(UUID issuerId);

    void checkExpiringConsents();
}
