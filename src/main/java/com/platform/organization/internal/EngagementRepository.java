package com.platform.organization.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface EngagementRepository extends JpaRepository<Engagement, UUID> {

    Optional<Engagement> findByMerchantBankerOrgIdAndIssuerOrgIdAndFilingIdAndRevokedAtIsNull(
            UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId);
}
