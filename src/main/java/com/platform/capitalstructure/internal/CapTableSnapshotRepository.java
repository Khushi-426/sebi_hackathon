package com.platform.capitalstructure.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

interface CapTableSnapshotRepository extends JpaRepository<CapTableSnapshot, UUID> {

    Optional<CapTableSnapshot> findFirstByFilingIdOrderBySnapshotDateDesc(UUID filingId);

    Optional<CapTableSnapshot> findFirstByFilingIdAndSnapshotDateLessThanEqualOrderBySnapshotDateDesc(
            UUID filingId, LocalDate asOfDate);
}
