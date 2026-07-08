package com.platform.audit.api;

import java.time.Instant;
import java.util.UUID;

public record AuditLogDto(
        UUID id,
        Long seq,
        Instant occurredAt,
        AuditAction action,
        String actorType,
        UUID actorId,
        UUID organizationId,
        String entityType,
        UUID entityId,
        String reason,
        String rowHash
) {}
