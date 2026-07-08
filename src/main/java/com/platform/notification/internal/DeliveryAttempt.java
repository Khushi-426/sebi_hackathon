package com.platform.notification.internal;

import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/** One delivery attempt on one channel (§3.18) — the auditable record that a notice went out. */
@Entity
@Table(name = "delivery_attempt")
public class DeliveryAttempt extends BaseEntity {

    @Column(name = "notification_id", nullable = false)
    private UUID notificationId;

    @Column(name = "channel", nullable = false, length = 16)
    private String channel;

    @Column(name = "status", nullable = false, length = 16)
    private String status;

    @Column(name = "detail", length = 512)
    private String detail;

    protected DeliveryAttempt() {}

    public DeliveryAttempt(UUID notificationId, String channel, String status, String detail) {
        this.notificationId = notificationId;
        this.channel = channel;
        this.status = status;
        this.detail = detail;
    }
}
