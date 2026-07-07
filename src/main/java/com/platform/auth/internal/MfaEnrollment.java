package com.platform.auth.internal;

import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * A user's TOTP enrolment. The shared secret must be stored under field-level envelope encryption
 * in production (design 13); this column holds the encrypted form. Only a {@code confirmed}
 * enrolment satisfies the MFA requirement.
 */
@Entity
@Table(name = "mfa_enrollment")
class MfaEnrollment extends BaseEntity {

    @Column(name = "user_id", nullable = false, updatable = false, unique = true)
    private UUID userId;

    /** Base32 TOTP secret (envelope-encrypted at rest in production). */
    @Column(name = "secret", nullable = false, length = 256)
    private String secret;

    @Column(name = "confirmed", nullable = false)
    private boolean confirmed;

    protected MfaEnrollment() {
    }

    MfaEnrollment(UUID userId, String secret) {
        this.userId = userId;
        this.secret = secret;
        this.confirmed = false;
    }

    UUID getUserId() {
        return userId;
    }

    String getSecret() {
        return secret;
    }

    boolean isConfirmed() {
        return confirmed;
    }

    void confirm() {
        this.confirmed = true;
    }
}
