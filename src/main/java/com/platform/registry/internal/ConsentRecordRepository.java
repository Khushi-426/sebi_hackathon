package com.platform.registry.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ConsentRecordRepository extends JpaRepository<ConsentRecord, UUID> {

    Optional<ConsentRecord> findFirstByIssuerIdAndScopeAndStatusAndDeletedAtIsNullOrderByExpiresAtDesc(
            UUID issuerId, String scope, String status);

    List<ConsentRecord> findByIssuerIdAndDeletedAtIsNullOrderByGrantedAtDesc(UUID issuerId);

    List<ConsentRecord> findByStatusAndDeletedAtIsNull(String status);
}
