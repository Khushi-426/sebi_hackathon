package com.platform.verification.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface VerificationRunRepository extends JpaRepository<VerificationRun, UUID> {

    Optional<VerificationRun> findFirstBySectionVersionIdOrderByExecutedAtDesc(UUID sectionVersionId);

    List<VerificationRun> findByFilingIdOrderByExecutedAtDesc(UUID filingId);

    List<VerificationRun> findBySectionVersionIdOrderByExecutedAtDesc(UUID sectionVersionId);
}
