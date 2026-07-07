package com.platform.generation.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

interface SectionTemplateRepository extends JpaRepository<SectionTemplate, UUID> {
    Optional<SectionTemplate> findBySectionCodeAndActiveTrue(String sectionCode);
    Optional<SectionTemplate> findBySectionCode(String sectionCode);
}
