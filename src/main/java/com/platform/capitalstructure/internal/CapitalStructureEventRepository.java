package com.platform.capitalstructure.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface CapitalStructureEventRepository extends JpaRepository<CapitalStructureEvent, UUID> {

    List<CapitalStructureEvent> findByFilingIdAndDeletedAtIsNullOrderByEventDateAsc(UUID filingId);

    List<CapitalStructureEvent> findByFilingIdAndEventDateLessThanEqualAndDeletedAtIsNullOrderByEventDateAsc(
            UUID filingId, LocalDate asOfDate);
}
