package com.platform.notification.internal;

import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/** Per-user, per-category channel toggles (§3.18). Absent preference = in-app on, email off. */
@Entity
@Table(name = "notification_preference")
public class NotificationPreference extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "category", nullable = false, length = 64)
    private String category;

    @Column(name = "in_app", nullable = false)
    private boolean inApp = true;

    @Column(name = "email", nullable = false)
    private boolean email;

    protected NotificationPreference() {}

    public NotificationPreference(UUID userId, String category, boolean inApp, boolean email) {
        this.userId = userId;
        this.category = category;
        this.inApp = inApp;
        this.email = email;
    }

    void update(boolean inApp, boolean email) {
        this.inApp = inApp;
        this.email = email;
    }

    boolean isInApp() { return inApp; }
    boolean isEmail() { return email; }
}
