package com.platform.aiintegration.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ModelInvocationRepository extends JpaRepository<ModelInvocation, UUID> {

    List<ModelInvocation> findByAiJobId(UUID aiJobId);
}
