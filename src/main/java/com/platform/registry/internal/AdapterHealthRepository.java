package com.platform.registry.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface AdapterHealthRepository extends JpaRepository<AdapterHealth, UUID> {

    Optional<AdapterHealth> findByAdapterName(String adapterName);
}
