package com.platform.evidence.internal;

import com.platform.evidence.api.FactValueHistoryDto;
import com.platform.shared.id.Uuid7;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Append-only history of fact value mutations. Each row records the before/after JSON
 * values, who made the change, and why. No optimistic-lock version — rows are never
 * updated after insertion.
 */
@Entity
@Table(name = "fact_value_history")
class FactValueHistory {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id = Uuid7.next();

    @Column(name = "fact_id", nullable = false, updatable = false)
    private UUID factId;

    @Column(name = "old_value", columnDefinition = "jsonb")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "jsonb")
    private String newValue;

    @Column(name = "changed_by")
    private UUID changedBy;

    @Column(name = "cause", length = 512)
    private String cause;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected FactValueHistory() {
    }

    FactValueHistory(UUID factId, String oldValue, String newValue, UUID changedBy, String cause) {
        this.factId = factId;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedBy = changedBy;
        this.cause = cause;
    }

    UUID getId() {
        return id;
    }

    UUID getFactId() {
        return factId;
    }

    String getOldValue() {
        return oldValue;
    }

    String getNewValue() {
        return newValue;
    }

    UUID getChangedBy() {
        return changedBy;
    }

    String getCause() {
        return cause;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    FactValueHistoryDto toDto() {
        return new FactValueHistoryDto(id, factId, oldValue, newValue, changedBy, cause, createdAt);
    }
}
