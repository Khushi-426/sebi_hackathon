package com.platform.workflow.internal;

import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One SLA deadline armed on state entry (§10.2). The sweep fires a breach when {@code dueAt} passes
 * while still {@code ARMED}; transitioning out of the state cancels it.
 */
@Entity
@Table(name = "sla_timer")
public class SlaTimer extends BaseEntity {

    @Column(name = "instance_id", nullable = false)
    private UUID instanceId;

    @Column(name = "state", nullable = false, length = 64)
    private String state;

    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @Column(name = "severity", nullable = false, length = 32)
    private String severity;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "ARMED";

    protected SlaTimer() {}

    public SlaTimer(UUID instanceId, String state, Instant dueAt, String severity) {
        this.instanceId = instanceId;
        this.state = state;
        this.dueAt = dueAt;
        this.severity = severity;
        this.status = "ARMED";
    }

    void markBreached() { this.status = "BREACHED"; }
    void cancel() { this.status = "CANCELLED"; }

    UUID getInstanceId() { return instanceId; }
    String getState() { return state; }
    Instant getDueAt() { return dueAt; }
    String getSeverity() { return severity; }
    String getStatus() { return status; }
}
