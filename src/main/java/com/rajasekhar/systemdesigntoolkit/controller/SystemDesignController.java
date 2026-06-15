package com.rajasekhar.systemdesigntoolkit.controller;

import com.rajasekhar.systemdesigntoolkit.dto.ApiResponse;
import com.rajasekhar.systemdesigntoolkit.service.circuitbreaker.ExternalPaymentService;
import com.rajasekhar.systemdesigntoolkit.service.distributedlock.DistributedLockService;
import com.rajasekhar.systemdesigntoolkit.service.idempotency.IdempotencyService;
import com.rajasekhar.systemdesigntoolkit.service.ratelimiter.RateLimiterService;
import com.rajasekhar.systemdesigntoolkit.service.retry.RetryService;
import com.rajasekhar.systemdesigntoolkit.service.saga.OrderSagaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/patterns")
@RequiredArgsConstructor
@Tag(name = "System Design Toolkit", description = "Production-grade distributed systems pattern demonstrations")
public class SystemDesignController {

    private final RateLimiterService rateLimiterService;
    private final ExternalPaymentService externalPaymentService;
    private final IdempotencyService idempotencyService;
    private final RetryService retryService;
    private final DistributedLockService distributedLockService;
    private final OrderSagaService orderSagaService;

    // ─── Rate Limiter ───────────────────────────────────────────
    @GetMapping("/rate-limiter/{clientId}")
    @Operation(summary = "Token bucket rate limiter — 5 requests per minute per client")
    public ResponseEntity<ApiResponse<Map<String, Object>>> rateLimiter(@PathVariable String clientId) {
        Map<String, Object> result = rateLimiterService.checkRateLimit(clientId);
        boolean allowed = (boolean) result.get("allowed");
        return ResponseEntity.ok(allowed
                ? ApiResponse.success("RATE_LIMITER", "Request allowed", result)
                : ApiResponse.failure("RATE_LIMITER", "Rate limit exceeded"));
    }

    @DeleteMapping("/rate-limiter/{clientId}/reset")
    @Operation(summary = "Reset rate limit for a client")
    public ResponseEntity<ApiResponse<Map<String, Object>>> resetRateLimit(@PathVariable String clientId) {
        return ResponseEntity.ok(ApiResponse.success("RATE_LIMITER", "Reset successful",
                rateLimiterService.resetRateLimit(clientId)));
    }

    // ─── Circuit Breaker ─────────────────────────────────────────
    @GetMapping("/circuit-breaker")
    @Operation(summary = "Circuit breaker with fallback — pass simulateFailure=true to trip the breaker")
    public ResponseEntity<ApiResponse<Map<String, Object>>> circuitBreaker(
            @RequestParam String paymentId,
            @RequestParam(defaultValue = "false") boolean simulateFailure) {
        Map<String, Object> result = externalPaymentService.processPayment(paymentId, simulateFailure);
        return ResponseEntity.ok(ApiResponse.success("CIRCUIT_BREAKER",
                result.get("status").toString(), result));
    }

    // ─── Idempotency ─────────────────────────────────────────────
    @PostMapping("/idempotency")
    @Operation(summary = "Idempotent request processing — same key returns cached result")
    public ResponseEntity<ApiResponse<Map<String, Object>>> idempotency(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestParam String payload) {
        Map<String, Object> result = idempotencyService.processWithIdempotency(idempotencyKey, payload);
        return ResponseEntity.ok(ApiResponse.success("IDEMPOTENCY",
                result.get("message").toString(), result));
    }

    // ─── Retry with Backoff ───────────────────────────────────────
    @GetMapping("/retry")
    @Operation(summary = "Retry with exponential backoff — failUntilAttempt controls when it succeeds")
    public ResponseEntity<ApiResponse<Map<String, Object>>> retry(
            @RequestParam String requestId,
            @RequestParam(defaultValue = "2") int failUntilAttempt) {
        Map<String, Object> result = retryService.callWithRetry(requestId, failUntilAttempt);
        return ResponseEntity.ok(ApiResponse.success("RETRY_WITH_BACKOFF",
                result.get("message").toString(), result));
    }

    // ─── Distributed Lock ─────────────────────────────────────────
    @PostMapping("/distributed-lock/{resourceId}")
    @Operation(summary = "Distributed lock via Redis SETNX — prevents concurrent access to shared resource")
    public ResponseEntity<ApiResponse<Map<String, Object>>> distributedLock(@PathVariable String resourceId) {
        Map<String, Object> result = distributedLockService.processWithLock(resourceId);
        return ResponseEntity.ok(ApiResponse.success("DISTRIBUTED_LOCK",
                result.get("message").toString(), result));
    }

    // ─── Saga Pattern ─────────────────────────────────────────────
    @PostMapping("/saga")
    @Operation(summary = "Orchestration saga — simulatePaymentFailure=true triggers compensation")
    public ResponseEntity<ApiResponse<Map<String, Object>>> saga(
            @RequestParam String orderId,
            @RequestParam(defaultValue = "false") boolean simulatePaymentFailure) {
        Map<String, Object> result = orderSagaService.executeOrderSaga(orderId, simulatePaymentFailure);
        return ResponseEntity.ok(ApiResponse.success("SAGA", result.get("message").toString(), result));
    }
}
