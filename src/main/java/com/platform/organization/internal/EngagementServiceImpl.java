package com.platform.organization.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.organization.api.EngagementRef;
import com.platform.organization.api.EngagementScope;
import com.platform.organization.api.EngagementService;
import com.platform.organization.api.OrganizationRef;
import com.platform.organization.api.OrganizationService;
import com.platform.organization.api.OrganizationType;
import com.platform.organization.events.EngagementCreated;
import com.platform.organization.events.EngagementRevoked;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
class EngagementServiceImpl implements EngagementService {

    private final EngagementRepository repository;
    private final OrganizationService organizationService;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    EngagementServiceImpl(
            EngagementRepository repository,
            OrganizationService organizationService,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.repository = repository;
        this.organizationService = organizationService;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public EngagementRef grant(
            UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId, Set<EngagementScope> scopes) {

        OrganizationRef mb = organizationService.require(merchantBankerOrgId);
        OrganizationRef issuer = organizationService.require(issuerOrgId);
        if (mb.type() != OrganizationType.MERCHANT_BANKER_FIRM) {
            throw new IllegalArgumentException("Grantee must be a merchant banker firm: " + merchantBankerOrgId);
        }
        if (issuer.type() != OrganizationType.ISSUER_COMPANY) {
            throw new IllegalArgumentException("Grantor must be an issuer company: " + issuerOrgId);
        }
        repository.findByMerchantBankerOrgIdAndIssuerOrgIdAndFilingIdAndRevokedAtIsNull(
                        merchantBankerOrgId, issuerOrgId, filingId)
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("An active engagement already exists: " + existing.getId());
                });

        Engagement engagement = repository.save(
                new Engagement(merchantBankerOrgId, issuerOrgId, filingId, scopes));

        auditService.record(AuditEntry.created("engagement", engagement.getId(), scopes.toString()));
        events.publishEvent(new EngagementCreated(
                engagement.getId(), merchantBankerOrgId, issuerOrgId, filingId));

        return toRef(engagement);
    }

    @Override
    @Transactional
    public void revoke(UUID engagementId) {
        Engagement engagement = repository.findById(engagementId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown engagement: " + engagementId));
        if (engagement.isRevoked()) {
            return; // idempotent
        }
        engagement.revoke(Instant.now());
        repository.save(engagement);

        auditService.record(AuditEntry.transition("engagement", engagementId, "revoked"));
        events.publishEvent(new EngagementRevoked(
                engagement.getId(),
                engagement.getMerchantBankerOrgId(),
                engagement.getIssuerOrgId(),
                engagement.getFilingId()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EngagementRef> activeEngagement(UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId) {
        return repository.findByMerchantBankerOrgIdAndIssuerOrgIdAndFilingIdAndRevokedAtIsNull(
                        merchantBankerOrgId, issuerOrgId, filingId)
                .map(EngagementServiceImpl::toRef);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasScope(
            UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId, EngagementScope scope) {
        return activeEngagement(merchantBankerOrgId, issuerOrgId, filingId)
                .map(e -> e.scopes().contains(scope))
                .orElse(false);
    }

    private static EngagementRef toRef(Engagement e) {
        return new EngagementRef(
                e.getId(),
                e.getMerchantBankerOrgId(),
                e.getIssuerOrgId(),
                e.getFilingId(),
                e.getScopes(),
                e.isRevoked());
    }
}
