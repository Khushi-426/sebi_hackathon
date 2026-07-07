package com.platform.consistency.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ComparisonDefinitionRepository extends JpaRepository<ComparisonDefinition, UUID> {

    Optional<ComparisonDefinition> findByCheckCode(String checkCode);

    List<ComparisonDefinition> findByActiveTrue();
}
