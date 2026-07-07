package com.platform.capitalstructure.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ShareholderRepository extends JpaRepository<Shareholder, UUID> {

    List<Shareholder> findByFilingIdAndDeletedAtIsNullOrderByNameAsc(UUID filingId);

    Optional<Shareholder> findFirstByFilingIdAndPanAndDeletedAtIsNull(UUID filingId, String pan);
}
