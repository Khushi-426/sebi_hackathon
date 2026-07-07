package com.platform.audit.api;

import java.util.UUID;

/**
 * Immutable description of one thing worth auditing. The audit service supplies the chain,
 * actor, and timestamp; the caller supplies only what happened.
 *
 * <p>{@code beforeDigest}/{@code afterDigest} are digests (not full copies) of the changed
 * state — enough to prove a change occurred without duplicating potentially sensitive payloads
 * into the audit table. {@code sensitiveClass} is set for {@link AuditAction#READ_SENSITIVE}.
 *
 * @param action        what happened
 * @param entityType    logical type of the affected/read entity (e.g. {@code "extracted_fact"})
 * @param entityId      affected/read entity id, nullable for non-entity events (e.g. login)
 * @param beforeDigest  digest of prior state, nullable
 * @param afterDigest   digest of new state, nullable
 * @param sensitiveClass sensitivity tag for reads (e.g. {@code "PAN"}), nullable otherwise
 * @param reason        optional human-readable reason (state transitions, overrides)
 */
public record AuditEntry(
        AuditAction action,
        String entityType,
        UUID entityId,
        String beforeDigest,
        String afterDigest,
        String sensitiveClass,
        String reason) {

    public static AuditEntry created(String entityType, UUID entityId, String afterDigest) {
        return new AuditEntry(AuditAction.CREATE, entityType, entityId, null, afterDigest, null, null);
    }

    public static AuditEntry updated(String entityType, UUID entityId, String beforeDigest, String afterDigest) {
        return new AuditEntry(AuditAction.UPDATE, entityType, entityId, beforeDigest, afterDigest, null, null);
    }

    public static AuditEntry sensitiveRead(String entityType, UUID entityId, String sensitiveClass) {
        return new AuditEntry(AuditAction.READ_SENSITIVE, entityType, entityId, null, null, sensitiveClass, null);
    }

    public static AuditEntry transition(String entityType, UUID entityId, String reason) {
        return new AuditEntry(AuditAction.STATE_TRANSITION, entityType, entityId, null, null, null, reason);
    }
}
