package com.rajasekhar.systemdesigntoolkit.service.ratelimiter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimiterService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final int MAX_REQUESTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    public Map<String, Object> checkRateLimit(String clientId) {
        String key = "rate_limit:" + clientId;
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == 1) {
            redisTemplate.expire(key, WINDOW);
        }

        boolean allowed = count <= MAX_REQUESTS;
        long remaining = Math.max(0, MAX_REQUESTS - count);

        log.info("Rate limit check for client={} count={} allowed={}", clientId, count, allowed);

        return Map.of(
                "clientId", clientId,
                "allowed", allowed,
                "requestCount", count,
                "remaining", remaining,
                "limit", MAX_REQUESTS,
                "windowMinutes", 1,
                "message", allowed ? "Request allowed" : "Rate limit exceeded"
        );
    }

    public Map<String, Object> resetRateLimit(String clientId) {
        String key = "rate_limit:" + clientId;
        redisTemplate.delete(key);
        return Map.of("clientId", clientId, "message", "Rate limit reset successfully");
    }
}
