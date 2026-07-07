package com.platform.auth.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.auth.api.CurrentPrincipal;
import com.platform.auth.api.SessionStoreUnavailableException;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Redis-backed opaque session store.
 *
 * <p>Layout: {@code sess:<token>} → principal JSON (with TTL); {@code usess:<userId>} → set of
 * that user's live tokens (for instant bulk revocation on deactivation). Any Redis failure is
 * surfaced as {@link SessionStoreUnavailableException} so the edge fails closed.
 */
@Component
class RedisSessionStore implements SessionStore {

    private static final String SESSION_PREFIX = "sess:";
    private static final String USER_INDEX_PREFIX = "usess:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    RedisSessionStore(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    @Override
    public void store(String token, CurrentPrincipal principal, Duration ttl) {
        try {
            redis.opsForValue().set(sessionKey(token), toJson(principal), ttl);
            redis.opsForSet().add(userIndexKey(principal.userId()), token);
        } catch (DataAccessException e) {
            throw new SessionStoreUnavailableException("Failed to persist session", e);
        }
    }

    @Override
    public Optional<CurrentPrincipal> resolve(String token, Duration slideTtl) {
        try {
            String json = redis.opsForValue().get(sessionKey(token));
            if (json == null) {
                return Optional.empty();
            }
            redis.expire(sessionKey(token), slideTtl);
            return Optional.of(fromJson(json));
        } catch (DataAccessException e) {
            throw new SessionStoreUnavailableException("Failed to resolve session", e);
        }
    }

    @Override
    public void revoke(String token) {
        try {
            String json = redis.opsForValue().get(sessionKey(token));
            redis.delete(sessionKey(token));
            if (json != null) {
                redis.opsForSet().remove(userIndexKey(fromJson(json).userId()), token);
            }
        } catch (DataAccessException e) {
            throw new SessionStoreUnavailableException("Failed to revoke session", e);
        }
    }

    @Override
    public void revokeAllForUser(UUID userId) {
        try {
            Set<String> tokens = redis.opsForSet().members(userIndexKey(userId));
            if (tokens != null) {
                for (String token : tokens) {
                    redis.delete(sessionKey(token));
                }
            }
            redis.delete(userIndexKey(userId));
        } catch (DataAccessException e) {
            throw new SessionStoreUnavailableException("Failed to revoke user sessions", e);
        }
    }

    private String sessionKey(String token) {
        return SESSION_PREFIX + token;
    }

    private String userIndexKey(UUID userId) {
        return USER_INDEX_PREFIX + userId;
    }

    private String toJson(CurrentPrincipal principal) {
        try {
            return objectMapper.writeValueAsString(principal);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize principal", e);
        }
    }

    private CurrentPrincipal fromJson(String json) {
        try {
            return objectMapper.readValue(json, CurrentPrincipal.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize principal", e);
        }
    }
}
