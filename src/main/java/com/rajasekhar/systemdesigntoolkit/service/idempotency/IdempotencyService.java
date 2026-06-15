package com.rajasekhar.systemdesigntoolkit.service.idempotency;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final Duration TTL = Duration.ofHours(24);

    public Map<String, Object> processWithIdempotency(String idempotencyKey, String payload) {
        String redisKey = "idempotency:" + idempotencyKey;
        String existing = redisTemplate.opsForValue().get(redisKey);

        if (existing != null) {
            log.info("Duplicate request detected for key={}", idempotencyKey);
            return Map.of(
                    "idempotencyKey", idempotencyKey,
                    "status", "DUPLICATE",
                    "cached", true,
                    "result", existing,
                    "message", "Duplicate request — returning cached result"
            );
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String result = "Processed: " + payload + " | TransactionId: " + transactionId;

        redisTemplate.opsForValue().set(redisKey, result, TTL);
        log.info("New request processed for key={} txnId={}", idempotencyKey, transactionId);

        return Map.of(
                "idempotencyKey", idempotencyKey,
                "status", "PROCESSED",
                "cached", false,
                "transactionId", transactionId,
                "result", result,
                "message", "Request processed successfully"
        );
    }
}
