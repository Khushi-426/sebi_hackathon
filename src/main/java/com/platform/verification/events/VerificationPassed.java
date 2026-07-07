package com.platform.verification.events;

import com.platform.shared.event.DomainEvent;

import java.util.UUID;

public record VerificationPassed(
        UUID verificationRunId,
        UUID organizationId,
        UUID filingId,
        UUID sectionVersionId,
        int totalClaimsChecked
) implements DomainEvent {

    @Override
    public String eventType() {
        return "verification.run.passed";
    }
}
