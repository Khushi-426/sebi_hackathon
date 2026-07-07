package com.platform.registry.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface RegistrySnapshotRepository extends JpaRepository<RegistrySnapshot, UUID> {

    Optional<RegistrySnapshot> findFirstByIssuerIdAndSourceAndDeletedAtIsNullOrderByPulledAtDesc(UUID issuerId, String source);

    List<RegistrySnapshot> findByIssuerIdAndDeletedAtIsNullOrderByPulledAtDesc(UUID issuerId);

    List<RegistrySnapshot> findByFilingIdAndDeletedAtIsNullOrderByPulledAtDesc(UUID filingId);
}
