package com.platform.registry.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.registry.api.ConsentRecordDto;
import com.platform.registry.api.ConsentService;
import com.platform.registry.api.GrantConsentCommand;
import com.platform.registry.events.ConsentExpiring;
import com.platform.registry.events.ConsentGranted;
import com.platform.registry.events.ConsentRevoked;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
class ConsentServiceImpl implements ConsentService {

    private static final String ENTITY_TYPE = "consent_record";

    private final ConsentRecordRepository repository;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    ConsentServiceImpl(
            ConsentRecordRepository repository,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.repository = repository;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public ConsentRecordDto grant(GrantConsentCommand cmd) {
        ConsentRecord record = new ConsentRecord(
                cmd.organizationId(),
                cmd.issuerId(),
                cmd.scope(),
                cmd.grantedBy(),
                Instant.now(),
                cmd.expiresAt(),
                cmd.consentArtifactS3Key(),
                "ACTIVE");

        record = repository.save(record);

        auditService.record(AuditEntry.created(ENTITY_TYPE, record.getId(), "Scope: " + cmd.scope()));
        events.publishEvent(new ConsentGranted(
                record.getId(),
                record.getOrganizationId(),
                record.getIssuerId(),
                record.getScope(),
                record.getExpiresAt()));

        return record.toDto();
    }

    @Override
    @Transactional
    public void revoke(UUID consentId, UUID revokedBy) {
        ConsentRecord record = repository.findById(consentId)
                .filter(c -> c.getDeletedAt() == null)
                .orElseThrow(() -> new IllegalArgumentException("Consent record not found: " + consentId));

        record.setStatus("REVOKED");
        record.setRevokedAt(Instant.now());
        repository.save(record);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, record.getId(), "Revoked by " + revokedBy));
        events.publishEvent(new ConsentRevoked(
                record.getId(),
                record.getOrganizationId(),
                record.getIssuerId(),
                record.getScope(),
                revokedBy));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isConsentActive(UUID issuerId, String scope) {
        return findActiveConsent(issuerId, scope).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConsentRecordDto> findActiveConsent(UUID issuerId, String scope) {
        return repository.findFirstByIssuerIdAndScopeAndStatusAndDeletedAtIsNullOrderByExpiresAtDesc(issuerId, scope, "ACTIVE")
                .filter(c -> c.getExpiresAt().isAfter(Instant.now()))
                .map(ConsentRecord::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentRecordDto> findConsentsByIssuer(UUID issuerId) {
        return repository.findByIssuerIdAndDeletedAtIsNullOrderByGrantedAtDesc(issuerId).stream()
                .map(ConsentRecord::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void checkExpiringConsents() {
        Instant warnThreshold = Instant.now().plus(7, ChronoUnit.DAYS);
        List<ConsentRecord> activeConsents = repository.findByStatusAndDeletedAtIsNull("ACTIVE");

        for (ConsentRecord c : activeConsents) {
            if (c.getExpiresAt().isBefore(Instant.now())) {
                c.setStatus("EXPIRED");
                repository.save(c);
                auditService.record(AuditEntry.transition(ENTITY_TYPE, c.getId(), "Auto-expired"));
            } else if (c.getExpiresAt().isBefore(warnThreshold)) {
                events.publishEvent(new ConsentExpiring(
                        c.getId(),
                        c.getOrganizationId(),
                        c.getIssuerId(),
                        c.getScope(),
                        c.getExpiresAt()));
            }
        }
    }
}
