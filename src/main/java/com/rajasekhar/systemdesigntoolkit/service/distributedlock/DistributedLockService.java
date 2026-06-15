package com.rajasekhar.systemdesigntoolkit.service.distributedlock;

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
public class DistributedLockService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final Duration LOCK_TTL = Duration.ofSeconds(30);

    public Map<String, Object> processWithLock(String resourceId) {
        String lockKey = "lock:" + resourceId;
        String lockValue = UUID.randomUUID().toString();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, lockValue, LOCK_TTL);

        if (Boolean.FALSE.equals(acquired)) {
            String holder = redisTemplate.opsForValue().get(lockKey);
            log.warn("Lock already held for resource={}", resourceId);
            return Map.of(
                    "resourceId", resourceId,
                    "lockAcquired", false,
                    "message", "Resource is locked by another process",
                    "lockHolder", holder != null ? holder : "unknown"
            );
        }

        try {
            log.info("Lock acquired for resource={} lockValue={}", resourceId, lockValue);
            Thread.sleep(100);

            return Map.of(
                    "resourceId", resourceId,
                    "lockAcquired", true,
                    "lockValue", lockValue,
                    "message", "Critical section executed successfully with distributed lock"
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Map.of("resourceId", resourceId, "message", "Processing interrupted");
        } finally {
            String currentValue = redisTemplate.opsForValue().get(lockKey);
            if (lockValue.equals(currentValue)) {
                redisTemplate.delete(lockKey);
                log.info("Lock released for resource={}", resourceId);
            }
        }
    }
}
