package com.platform.merchantbanker.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface MerchantBankerFirmRepository extends JpaRepository<MerchantBankerFirm, UUID> {

    boolean existsBySebiRegistrationNo(String sebiRegistrationNo);
}
