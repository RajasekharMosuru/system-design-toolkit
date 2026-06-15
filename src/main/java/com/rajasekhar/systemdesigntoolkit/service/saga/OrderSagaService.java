package com.rajasekhar.systemdesigntoolkit.service.saga;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class OrderSagaService {

    public Map<String, Object> executeOrderSaga(String orderId, boolean simulatePaymentFailure) {
        List<String> completedSteps = new ArrayList<>();
        List<String> compensatedSteps = new ArrayList<>();
        String sagaId = "SAGA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        try {
            // Step 1 - Reserve Inventory
            log.info("[{}] Step 1: Reserving inventory for order={}", sagaId, orderId);
            completedSteps.add("INVENTORY_RESERVED");

            // Step 2 - Process Payment
            log.info("[{}] Step 2: Processing payment for order={}", sagaId, orderId);
            if (simulatePaymentFailure) {
                throw new RuntimeException("Payment gateway declined the transaction");
            }
            completedSteps.add("PAYMENT_PROCESSED");

            // Step 3 - Send Confirmation
            log.info("[{}] Step 3: Sending confirmation for order={}", sagaId, orderId);
            completedSteps.add("CONFIRMATION_SENT");

            return Map.of(
                    "sagaId", sagaId,
                    "orderId", orderId,
                    "status", "COMPLETED",
                    "completedSteps", completedSteps,
                    "compensatedSteps", compensatedSteps,
                    "message", "Order saga completed successfully"
            );

        } catch (Exception e) {
            log.error("[{}] Saga failed, starting compensation. Error={}", sagaId, e.getMessage());

            for (int i = completedSteps.size() - 1; i >= 0; i--) {
                String step = completedSteps.get(i);
                log.info("[{}] Compensating step={}", sagaId, step);
                compensatedSteps.add("COMPENSATED_" + step);
            }

            return Map.of(
                    "sagaId", sagaId,
                    "orderId", orderId,
                    "status", "COMPENSATED",
                    "completedSteps", completedSteps,
                    "compensatedSteps", compensatedSteps,
                    "failureReason", e.getMessage(),
                    "message", "Saga failed — all completed steps have been compensated"
            );
        }
    }
}
