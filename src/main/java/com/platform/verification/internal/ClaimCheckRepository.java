package com.platform.verification.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ClaimCheckRepository extends JpaRepository<ClaimCheck, UUID> {

    List<ClaimCheck> findByVerificationRunId(UUID verificationRunId);

    List<ClaimCheck> findByVerificationRunIdAndStatusNot(UUID verificationRunId, String status);
}
