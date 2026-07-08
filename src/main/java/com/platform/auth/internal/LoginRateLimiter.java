package com.platform.auth.internal;

import com.platform.auth.api.SessionStoreUnavailableException;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.UUID;

@Component
class LoginRateLimiter {

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<Long> script;

    public LoginRateLimiter(StringRedisTemplate redis) {
        this.redis = redis;
        String lua = "local key = KEYS[1]\n" +
                     "local now = tonumber(ARGV[1])\n" +
                     "local windowSecs = tonumber(ARGV[2])\n" +
                     "local limit = tonumber(ARGV[3])\n" +
                     "local clearBefore = now - (windowSecs * 1000)\n" +
                     "redis.call('ZREMRANGEBYSCORE', key, 0, clearBefore)\n" +
                     "local amount = redis.call('ZCARD', key)\n" +
                     "if amount < limit then\n" +
                     "    redis.call('ZADD', key, now, ARGV[4])\n" +
                     "    redis.call('EXPIRE', key, windowSecs)\n" +
                     "    return 1\n" +
                     "else\n" +
                     "    return 0\n" +
                     "end";
        this.script = new DefaultRedisScript<>(lua, Long.class);
    }

    public void checkLimit(String ip, String email) {
        String key = "rate_limit:login:" + ip + ":" + email;
        long now = Instant.now().toEpochMilli();
        long windowSecs = 60; // 60 seconds window
        long limit = 5;       // 5 requests per minute

        try {
            Long result = redis.execute(script, Collections.singletonList(key),
                    String.valueOf(now),
                    String.valueOf(windowSecs),
                    String.valueOf(limit),
                    UUID.randomUUID().toString());
            if (result != null && result == 0L) {
                throw new RateLimitExceededException("Too many login attempts. Please try again later.");
            }
        } catch (DataAccessException e) {
            // Fail closed on Redis outage
            throw new SessionStoreUnavailableException("Redis unavailable for rate limiting", e);
        }
    }
}
