package com.platform.registry.internal;

import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "adapter_health")
class AdapterHealth extends BaseEntity {

    @Column(name = "adapter_name", nullable = false, unique = true, length = 64)
    private String adapterName;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "last_probe_at", nullable = false)
    private Instant lastProbeAt;

    @Column(name = "error_message", length = 1024)
    private String errorMessage;

    @Column(name = "consecutive_failures", nullable = false)
    private int consecutiveFailures;

    protected AdapterHealth() {
        // JPA
    }

    AdapterHealth(String adapterName, String status, Instant lastProbeAt) {
        this.adapterName = adapterName;
        this.status = status;
        this.lastProbeAt = lastProbeAt;
        this.consecutiveFailures = 0;
    }

    String getAdapterName() {
        return adapterName;
    }

    String getStatus() {
        return status;
    }

    void setStatus(String status) {
        this.status = status;
    }

    Instant getLastProbeAt() {
        return lastProbeAt;
    }

    void setLastProbeAt(Instant lastProbeAt) {
        this.lastProbeAt = lastProbeAt;
    }

    String getErrorMessage() {
        return errorMessage;
    }

    void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    int getConsecutiveFailures() {
        return consecutiveFailures;
    }

    void setConsecutiveFailures(int consecutiveFailures) {
        this.consecutiveFailures = consecutiveFailures;
    }

    void recordSuccess(Instant probeTime) {
        this.status = "UP";
        this.lastProbeAt = probeTime;
        this.errorMessage = null;
        this.consecutiveFailures = 0;
    }

    void recordFailure(Instant probeTime, String error, String newStatus) {
        this.status = newStatus;
        this.lastProbeAt = probeTime;
        this.errorMessage = error;
        this.consecutiveFailures++;
    }
}
