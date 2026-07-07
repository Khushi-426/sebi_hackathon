package com.platform.review.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ReviewExceptionRepository extends JpaRepository<ReviewException, UUID> {
    List<ReviewException> findByFilingIdAndStatus(UUID filingId, String status);
    List<ReviewException> findByFilingId(UUID filingId);
    Optional<ReviewException> findByReferenceId(UUID referenceId);
}
