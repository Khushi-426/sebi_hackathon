package com.platform.auth.api;

/**
 * Raised when the session store (Redis) cannot be reached. The security filter translates this
 * into a 503 — the platform fails <b>closed</b>, never treating an unverifiable session as valid
 * (design 3.1, 15).
 */
public class SessionStoreUnavailableException extends RuntimeException {

    public SessionStoreUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
