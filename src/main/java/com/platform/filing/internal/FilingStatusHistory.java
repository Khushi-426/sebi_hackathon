package com.platform.filing.internal;

import com.platform.filing.api.FilingStatus;
import com.platform.filing.api.FilingStatusHistoryDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

/** Append-only record of every filing status transition, with actor and reason (§3.6, §4.2). */
@Entity
@Table(name = "filing_status_history")
public class FilingStatusHistory extends BaseEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 32)
    private FilingStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 32)
    private FilingStatus toStatus;

    @Column(name = "actor_id")
    private UUID actorId;

    @Column(name = "reason", length = 1024)
    private String reason;

    protected FilingStatusHistory() {}

    public FilingStatusHistory(UUID filingId, FilingStatus fromStatus, FilingStatus toStatus,
                               UUID actorId, String reason) {
        this.filingId = filingId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.actorId = actorId;
        this.reason = reason;
    }

    public FilingStatusHistoryDto toDto() {
        return new FilingStatusHistoryDto(getId(), filingId, fromStatus, toStatus, actorId, reason, getCreatedAt());
    }

    public UUID getFilingId() { return filingId; }
    public FilingStatus getToStatus() { return toStatus; }
}
