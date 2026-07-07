package com.platform.auth.internal;

import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/** A user's password credential. The stored value is an Argon2id hash — never the password. */
@Entity
@Table(name = "credential")
class Credential extends BaseEntity {

    @Column(name = "user_id", nullable = false, updatable = false, unique = true)
    private UUID userId;

    @Column(name = "password_hash", nullable = false, length = 256)
    private String passwordHash;

    protected Credential() {
    }

    Credential(UUID userId, String passwordHash) {
        this.userId = userId;
        this.passwordHash = passwordHash;
    }

    UUID getUserId() {
        return userId;
    }

    String getPasswordHash() {
        return passwordHash;
    }

    void changePasswordHash(String newHash) {
        this.passwordHash = newHash;
    }
}
