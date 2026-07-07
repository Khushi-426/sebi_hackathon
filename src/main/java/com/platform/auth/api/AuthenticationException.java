package com.platform.auth.api;

/**
 * Thrown on any authentication failure. The message is deliberately generic at the API edge so
 * the response never reveals whether the email exists, the password was wrong, or MFA failed.
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
