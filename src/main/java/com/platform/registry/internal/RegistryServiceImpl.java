package com.platform.registry.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.registry.api.ConsentService;
import com.platform.registry.api.PullCommand;
import com.platform.registry.api.RegistryService;
import com.platform.registry.api.RegistrySnapshotDto;
import com.platform.registry.events.AdapterSchemaDriftDetected;
import com.platform.registry.events.RegistryDiffDetected;
import com.platform.registry.events.RegistrySnapshotReceived;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
class RegistryServiceImpl implements RegistryService {

    private static final String ENTITY_TYPE = "registry_snapshot";

    private final RegistrySnapshotRepository repository;
    private final AdapterHealthRepository healthRepository;
    private final ConsentService consentService;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;
    private final Map<String, RegistryAdapter> adapters;

    RegistryServiceImpl(
            RegistrySnapshotRepository repository,
            AdapterHealthRepository healthRepository,
            ConsentService consentService,
            AuditService auditService,
            ApplicationEventPublisher events,
            List<RegistryAdapter> adapterList) {
        this.repository = repository;
        this.healthRepository = healthRepository;
        this.consentService = consentService;
        this.auditService = auditService;
        this.events = events;
        this.adapters = adapterList.stream()
                .collect(Collectors.toMap(RegistryAdapter::getSource, Function.identity()));
    }

    @Override
    @Transactional
    public RegistrySnapshotDto pull(PullCommand cmd) {
        RegistryAdapter adapter = adapters.get(cmd.source());
        if (adapter == null) {
            throw new IllegalArgumentException("Unknown registry source adapter: " + cmd.source());
        }

        if (adapter.requiresConsent() && !consentService.isConsentActive(cmd.issuerId(), adapter.getRequiredConsentScope())) {
            throw new IllegalStateException("Active consent required for scope " + adapter.getRequiredConsentScope()
                    + " before pulling from " + cmd.source());
        }

        RegistryAdapter.AdapterPullResult result;
        try {
            result = adapter.pull(cmd.issuerId(), Collections.emptyMap());
        } catch (Exception e) {
            recordAdapterHealth(cmd.source(), false, e.getMessage(), "DOWN");
            throw new IllegalStateException("Failed to pull from registry adapter " + cmd.source(), e);
        }
        recordAdapterHealth(cmd.source(), true, null, "UP");

        Optional<RegistrySnapshot> prevOpt = repository.findFirstByIssuerIdAndSourceAndDeletedAtIsNullOrderByPulledAtDesc(
                cmd.issuerId(), cmd.source());

        String diffJson = null;
        if (prevOpt.isPresent() && !prevOpt.get().getPayloadHash().equals(result.sha256Hash())) {
            diffJson = "{\"status\": \"CHANGED\", \"prevHash\": \"" + prevOpt.get().getPayloadHash()
                    + "\", \"newHash\": \"" + result.sha256Hash() + "\"}";
        }

        RegistrySnapshot snapshot = new RegistrySnapshot(
                cmd.organizationId(),
                cmd.filingId(),
                cmd.issuerId(),
                cmd.source(),
                Instant.now(),
                "s3://registry-snapshots/" + cmd.source() + "/" + UUID.randomUUID() + ".json",
                result.sha256Hash(),
                diffJson,
                "SUCCESS");

        snapshot = repository.save(snapshot);

        auditService.record(AuditEntry.created(ENTITY_TYPE, snapshot.getId(), result.sha256Hash()));
        events.publishEvent(new RegistrySnapshotReceived(
                snapshot.getId(),
                snapshot.getOrganizationId(),
                snapshot.getFilingId(),
                snapshot.getIssuerId(),
                snapshot.getSource()));

        if (diffJson != null) {
            events.publishEvent(new RegistryDiffDetected(
                    snapshot.getId(),
                    snapshot.getOrganizationId(),
                    snapshot.getFilingId(),
                    snapshot.getIssuerId(),
                    snapshot.getSource(),
                    diffJson));
        }

        return snapshot.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RegistrySnapshotDto> findLatestSnapshot(UUID issuerId, String source) {
        return repository.findFirstByIssuerIdAndSourceAndDeletedAtIsNullOrderByPulledAtDesc(issuerId, source)
                .map(RegistrySnapshot::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrySnapshotDto> findSnapshotsByIssuer(UUID issuerId) {
        return repository.findByIssuerIdAndDeletedAtIsNullOrderByPulledAtDesc(issuerId).stream()
                .map(RegistrySnapshot::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrySnapshotDto> findSnapshotsByFiling(UUID filingId) {
        return repository.findByFilingIdAndDeletedAtIsNullOrderByPulledAtDesc(filingId).stream()
                .map(RegistrySnapshot::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void probeAdapterHealth(String adapterName) {
        RegistryAdapter adapter = adapters.get(adapterName);
        if (adapter == null) {
            return;
        }
        try {
            adapter.probeHealth();
            recordAdapterHealth(adapterName, true, null, "UP");
        } catch (Exception e) {
            recordAdapterHealth(adapterName, false, e.getMessage(), "DEGRADED");
            events.publishEvent(new AdapterSchemaDriftDetected(adapterName, e.getMessage()));
        }
    }

    private void recordAdapterHealth(String adapterName, boolean success, String error, String status) {
        AdapterHealth health = healthRepository.findByAdapterName(adapterName)
                .orElseGet(() -> new AdapterHealth(adapterName, "UP", Instant.now()));
        if (success) {
            health.recordSuccess(Instant.now());
        } else {
            health.recordFailure(Instant.now(), error, status);
        }
        healthRepository.save(health);
    }
}
