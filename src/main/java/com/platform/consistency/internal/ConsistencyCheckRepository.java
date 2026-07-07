package com.platform.consistency.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ConsistencyCheckRepository extends JpaRepository<ConsistencyCheck, UUID> {

    List<ConsistencyCheck> findByFilingIdAndDeletedAtIsNull(UUID filingId);

    List<ConsistencyCheck> findByFilingIdAndStatusAndDeletedAtIsNull(UUID filingId, String status);

    Optional<ConsistencyCheck> findByFilingIdAndCheckCodeAndDeletedAtIsNull(UUID filingId, String checkCode);
}
