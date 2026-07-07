package com.platform.auth.internal;

import com.platform.auth.api.AuthService;
import com.platform.user.events.UserDeactivated;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * When a user is deactivated, every one of their sessions is revoked immediately (design 3.1).
 * Fires after the deactivating transaction commits, so we never revoke sessions for a
 * deactivation that later rolls back.
 */
@Component
class UserDeactivationListener {

    private final AuthService authService;

    UserDeactivationListener(AuthService authService) {
        this.authService = authService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(UserDeactivated event) {
        authService.revokeAllForUser(event.userId());
    }
}
