package com.platform.auth.internal;

import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Audit metadata for a session. The token itself lives only in Redis (design 3.1); this row
 * records who logged in from where and when it was revoked, for the audit trail.
 */
@Entity
@Table(name = "session_metadata")
class SessionMetadata extends BaseEntity {

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "ip", length = 45)
    private String ip;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected SessionMetadata() {
    }

    SessionMetadata(UUID sessionId, UUID userId, UUID organizationId, String ip, String userAgent) {
        // The session id is the metadata row id, so Redis and audit refer to the same identifier.
        assignId(sessionId);
        this.userId = userId;
        this.organizationId = organizationId;
        this.ip = ip;
        this.userAgent = userAgent;
    }

    void revoke(Instant when) {
        if (revokedAt == null) {
            this.revokedAt = when;
        }
    }

    UUID getUserId() {
        return userId;
    }
}
