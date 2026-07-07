package com.platform.organization.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/**
 * Published when an MB firm is granted access to an issuer's filing. The filing module consumes
 * this to validate that an engagement exists before it accepts filing-scoped work.
 */
public record EngagementCreated(
        UUID engagementId,
        UUID merchantBankerOrgId,
        UUID issuerOrgId,
        UUID filingId) implements DomainEvent {

    @Override
    public String eventType() {
        return "engagement.created";
    }

    @Override
    public UUID filingId() {
        return filingId;
    }

    @Override
    public UUID organizationId() {
        return merchantBankerOrgId;
    }
}
