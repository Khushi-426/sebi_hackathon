package com.platform.organization.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

/** Published when an engagement is revoked; downstream modules must drop cached access grants. */
public record EngagementRevoked(
        UUID engagementId,
        UUID merchantBankerOrgId,
        UUID issuerOrgId,
        UUID filingId) implements DomainEvent {

    @Override
    public String eventType() {
        return "engagement.revoked";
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
