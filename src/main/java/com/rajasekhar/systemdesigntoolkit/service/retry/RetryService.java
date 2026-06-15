package com.rajasekhar.systemdesigntoolkit.service.retry;

import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class RetryService {

    private static int attemptCount = 0;

    @Retry(name = "externalService", fallbackMethod = "retryFallback")
    public Map<String, Object> callWithRetry(String requestId, int failUntilAttempt) {
        attemptCount++;
        log.info("Retry attempt #{} for requestId={}", attemptCount, requestId);

        if (attemptCount <= failUntilAttempt) {
            log.warn("Simulating failure on attempt #{}", attemptCount);
            throw new RuntimeException("Service temporarily unavailable (attempt " + attemptCount + ")");
        }

        int successAttempt = attemptCount;
        attemptCount = 0;

        return Map.of(
                "requestId", requestId,
                "status", "SUCCESS",
                "succeededOnAttempt", successAttempt,
                "message", "Request succeeded after retries"
        );
    }

    public Map<String, Object> retryFallback(String requestId, int failUntilAttempt, Throwable t) {
        attemptCount = 0;
        return Map.of(
                "requestId", requestId,
                "status", "FAILED",
                "message", "All retry attempts exhausted",
                "lastError", t.getMessage()
        );
    }
}
