package com.platform.registry.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistryService {

    RegistrySnapshotDto pull(PullCommand command);

    Optional<RegistrySnapshotDto> findLatestSnapshot(UUID issuerId, String source);

    List<RegistrySnapshotDto> findSnapshotsByIssuer(UUID issuerId);

    List<RegistrySnapshotDto> findSnapshotsByFiling(UUID filingId);

    void probeAdapterHealth(String adapterName);
}
