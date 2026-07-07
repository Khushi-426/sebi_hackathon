package com.platform.auth.internal;

import com.platform.user.api.RoleType;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Set;

/** Binds the {@code platform.security.*} configuration (see application.yml). */
@ConfigurationProperties(prefix = "platform.security")
class AuthProperties {

    private long sessionTtlSeconds = 3600;
    private long sessionIdleTtlSeconds = 900;
    private Set<RoleType> mfaRequiredRoles = Set.of();

    long getSessionTtlSeconds() {
        return sessionTtlSeconds;
    }

    void setSessionTtlSeconds(long sessionTtlSeconds) {
        this.sessionTtlSeconds = sessionTtlSeconds;
    }

    long getSessionIdleTtlSeconds() {
        return sessionIdleTtlSeconds;
    }

    void setSessionIdleTtlSeconds(long sessionIdleTtlSeconds) {
        this.sessionIdleTtlSeconds = sessionIdleTtlSeconds;
    }

    Set<RoleType> getMfaRequiredRoles() {
        return mfaRequiredRoles;
    }

    void setMfaRequiredRoles(Set<RoleType> mfaRequiredRoles) {
        this.mfaRequiredRoles = mfaRequiredRoles;
    }
}
