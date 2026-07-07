package com.platform.aiintegration.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface PromptVersionRepository extends JpaRepository<PromptVersion, UUID> {

    Optional<PromptVersion> findByNameAndDocTypeAndActiveTrue(String name, String docType);

    List<PromptVersion> findByDocType(String docType);
}
