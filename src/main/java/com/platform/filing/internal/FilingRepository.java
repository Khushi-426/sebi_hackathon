package com.platform.filing.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface FilingRepository extends JpaRepository<Filing, UUID> {

    List<Filing> findByMerchantBankerFirmId(UUID merchantBankerFirmId);

    List<Filing> findByMerchantBankerFirmIdAndStatus(UUID merchantBankerFirmId, com.platform.filing.api.FilingStatus status);

    List<Filing> findByRuleSetVersionIdIsNotNull();
}
