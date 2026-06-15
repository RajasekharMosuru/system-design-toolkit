package com.rajasekhar.systemdesigntoolkit.service.circuitbreaker;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class ExternalPaymentService {

    private static int callCount = 0;

    @CircuitBreaker(name = "externalService", fallbackMethod = "paymentFallback")
    public Map<String, Object> processPayment(String paymentId, boolean simulateFailure) {
        callCount++;
        log.info("Attempting payment processing for paymentId={} callCount={}", paymentId, callCount);

        if (simulateFailure) {
            throw new RuntimeException("External payment gateway timeout!");
        }

        return Map.of(
                "paymentId", paymentId,
                "status", "SUCCESS",
                "callCount", callCount,
                "message", "Payment processed successfully via external gateway"
        );
    }

    public Map<String, Object> paymentFallback(String paymentId, boolean simulateFailure, Throwable t) {
        log.warn("Circuit breaker fallback triggered for paymentId={} reason={}", paymentId, t.getMessage());
        return Map.of(
                "paymentId", paymentId,
                "status", "FALLBACK",
                "callCount", callCount,
                "message", "Payment queued for retry — external gateway unavailable",
                "fallbackReason", t.getMessage()
        );
    }
}
