package com.platform.capitalstructure.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CapitalStructureService {

    CapitalStructureEventDto recordEvent(RecordEventCommand command);

    ShareholderDto registerShareholder(UUID organizationId, UUID filingId, String name, String pan, String partyType, UUID directorId);

    List<CapitalStructureEventDto> findEventsByFiling(UUID filingId);

    List<ShareholderDto> findShareholdersByFiling(UUID filingId);

    CapTableSnapshotDto recomputeCapTable(UUID filingId, LocalDate asOfDate);

    Optional<CapTableSnapshotDto> findLatestSnapshot(UUID filingId);

    void verifyAllotmentContinuity(UUID filingId);
}
