package com.platform.verification.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record VerificationFailed(
        UUID verificationRunId,
        UUID organizationId,
        UUID filingId,
        UUID sectionVersionId,
        int totalClaimsChecked,
        int failedClaimsCount,
        String failureSummary
) implements DomainEvent {

    @Override
    public String eventType() {
        return "verification.run.failed";
    }
}
