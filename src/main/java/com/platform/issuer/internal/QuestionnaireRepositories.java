package com.platform.issuer.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface QuestionnaireDefinitionRepository extends JpaRepository<QuestionnaireDefinition, UUID> {
    Optional<QuestionnaireDefinition> findFirstByCodeOrderByDefinitionVersionDesc(String code);
    boolean existsByCode(String code);
}

interface QuestionnaireResponseRepository extends JpaRepository<QuestionnaireResponse, UUID> {
    List<QuestionnaireResponse> findByFilingIdOrderByCreatedAtDesc(UUID filingId);
}
