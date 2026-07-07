package com.platform.audit.internal;

import com.platform.shared.id.Uuid7;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import com.platform.audit.api.AuditAction;

import java.time.Instant;
import java.util.UUID;

/**
 * One append-only audit row. No JPA {@code @Version}, no soft delete, no update path — the DB
 * role the app uses holds INSERT-only on this table (design 4.2). The {@code seq} column is a
 * DB-assigned BIGSERIAL that gives the chain a strict total order for re-walking.
 */
@Entity
@Table(name = "audit_log")
class AuditLog {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id = Uuid7.next();

    /** Strict monotonic order for the hash chain; assigned by the DB sequence on insert. */
    @Generated(event = EventType.INSERT)
    @Column(name = "seq", insertable = false, updatable = false)
    private Long seq;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, updatable = false, length = 32)
    private AuditAction action;

    @Column(name = "actor_type", nullable = false, updatable = false, length = 16)
    private String actorType;

    @Column(name = "actor_id", nullable = false, updatable = false)
    private UUID actorId;

    @Column(name = "organization_id", updatable = false)
    private UUID organizationId;

    @Column(name = "entity_type", updatable = false, length = 64)
    private String entityType;

    @Column(name = "entity_id", updatable = false)
    private UUID entityId;

    @Column(name = "before_digest", updatable = false, length = 128)
    private String beforeDigest;

    @Column(name = "after_digest", updatable = false, length = 128)
    private String afterDigest;

    @Column(name = "sensitive_class", updatable = false, length = 32)
    private String sensitiveClass;

    @Column(name = "reason", updatable = false, length = 512)
    private String reason;

    @Column(name = "prev_row_hash", nullable = false, updatable = false, length = 64)
    private String prevRowHash;

    @Column(name = "row_hash", nullable = false, updatable = false, length = 64)
    private String rowHash;

    protected AuditLog() {
    }

    UUID getId() {
        return id;
    }

    Long getSeq() {
        return seq;
    }

    String getRowHash() {
        return rowHash;
    }

    String getPrevRowHash() {
        return prevRowHash;
    }

    Instant getOccurredAt() {
        return occurredAt;
    }

    AuditAction getAction() {
        return action;
    }

    String getActorType() {
        return actorType;
    }

    UUID getActorId() {
        return actorId;
    }

    UUID getOrganizationId() {
        return organizationId;
    }

    String getEntityType() {
        return entityType;
    }

    UUID getEntityId() {
        return entityId;
    }

    String getBeforeDigest() {
        return beforeDigest;
    }

    String getAfterDigest() {
        return afterDigest;
    }

    String getSensitiveClass() {
        return sensitiveClass;
    }

    String getReason() {
        return reason;
    }

    // --- package-private builder used only by AuditServiceImpl ---

    static Builder builder() {
        return new Builder();
    }

    static final class Builder {
        private final AuditLog row = new AuditLog();

        Builder occurredAt(Instant v) { row.occurredAt = v; return this; }
        Builder action(AuditAction v) { row.action = v; return this; }
        Builder actorType(String v) { row.actorType = v; return this; }
        Builder actorId(UUID v) { row.actorId = v; return this; }
        Builder organizationId(UUID v) { row.organizationId = v; return this; }
        Builder entityType(String v) { row.entityType = v; return this; }
        Builder entityId(UUID v) { row.entityId = v; return this; }
        Builder beforeDigest(String v) { row.beforeDigest = v; return this; }
        Builder afterDigest(String v) { row.afterDigest = v; return this; }
        Builder sensitiveClass(String v) { row.sensitiveClass = v; return this; }
        Builder reason(String v) { row.reason = v; return this; }
        Builder prevRowHash(String v) { row.prevRowHash = v; return this; }
        Builder rowHash(String v) { row.rowHash = v; return this; }

        AuditLog build() {
            return row;
        }
    }
}
