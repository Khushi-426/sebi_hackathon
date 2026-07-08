package com.platform.merchantbanker.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface MandateRepository extends JpaRepository<Mandate, UUID> {

    List<Mandate> findByMerchantBankerFirmId(UUID merchantBankerFirmId);
}
