package com.platform.generation.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface SectionVersionRepository extends JpaRepository<SectionVersion, UUID> {
    List<SectionVersion> findByDraftSectionIdOrderByVersionNumberDesc(UUID draftSectionId);
    Optional<SectionVersion> findFirstByDraftSectionIdOrderByVersionNumberDesc(UUID draftSectionId);
    List<SectionVersion> findByFilingId(UUID filingId);
}
