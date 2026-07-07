package com.platform.generation.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface DraftSectionRepository extends JpaRepository<DraftSection, UUID> {
    Optional<DraftSection> findByFilingIdAndSectionCodeAndDeletedAtIsNull(UUID filingId, String sectionCode);
    List<DraftSection> findByFilingIdAndDeletedAtIsNull(UUID filingId);
    List<DraftSection> findByReviewStatusNotAndDeletedAtIsNull(String reviewStatus);
}
