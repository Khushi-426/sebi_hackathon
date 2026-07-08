package com.platform.notification.internal;

import com.platform.notification.api.NotificationDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "notification")
public class Notification extends TenantScopedEntity {

    @Column(name = "recipient_id")
    private UUID recipientId;

    @Column(name = "filing_id")
    private UUID filingId;

    @Column(name = "category", nullable = false, length = 64)
    private String category;

    @Column(name = "title", nullable = false, length = 256)
    private String title;

    @Column(name = "body", length = 2048)
    private String body;

    @Column(name = "read_flag", nullable = false)
    private boolean read;

    protected Notification() {}

    public Notification(UUID organizationId, UUID recipientId, UUID filingId,
                        String category, String title, String body) {
        setOrganizationId(organizationId);
        this.recipientId = recipientId;
        this.filingId = filingId;
        this.category = category;
        this.title = title;
        this.body = body;
        this.read = false;
    }

    void markRead() { this.read = true; }

    public NotificationDto toDto() {
        return new NotificationDto(getId(), getOrganizationId(), recipientId, filingId,
                category, title, body, read, getCreatedAt());
    }

    UUID getRecipientId() { return recipientId; }
    UUID getFilingId() { return filingId; }
}
