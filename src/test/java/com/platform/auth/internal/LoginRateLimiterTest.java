package com.platform.auth.internal;

import com.platform.auth.api.SessionStoreUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginRateLimiterTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @InjectMocks
    private LoginRateLimiter rateLimiter;

    @Test
    void allowsRequestsBelowLimit() {
        String ip = "192.168.1.1";
        String email = "test@example.com";

        // Mock Lua script returning 1 (allowed)
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any(), any(), any()))
                .thenReturn(1L);

        assertDoesNotThrow(() -> rateLimiter.checkLimit(ip, email));
    }

    @Test
    void blocksRequestsAboveLimit() {
        String ip = "192.168.1.2";
        String email = "test2@example.com";

        // Mock Lua script returning 0 (blocked)
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any(), any(), any()))
                .thenReturn(0L);

        RateLimitExceededException ex = assertThrows(RateLimitExceededException.class, () -> {
            rateLimiter.checkLimit(ip, email);
        });

        assertEquals("Too many login attempts. Please try again later.", ex.getMessage());
    }

    @Test
    void failsClosedOnRedisOutage() {
        String ip = "192.168.1.3";
        String email = "test3@example.com";

        // Mock Redis failure
        when(redisTemplate.execute(any(DefaultRedisScript.class), anyList(), any(), any(), any(), any()))
                .thenThrow(new QueryTimeoutException("Redis is down"));

        SessionStoreUnavailableException ex = assertThrows(SessionStoreUnavailableException.class, () -> {
            rateLimiter.checkLimit(ip, email);
        });

        assertEquals("Redis unavailable for rate limiting", ex.getMessage());
    }
}
