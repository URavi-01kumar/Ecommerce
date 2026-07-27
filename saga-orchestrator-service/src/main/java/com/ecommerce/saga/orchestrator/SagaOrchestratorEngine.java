package com.ecommerce.saga.orchestrator;

import com.ecommerce.saga.dto.OrderCreatedEventDto;
import com.ecommerce.saga.entity.SagaState;
import com.ecommerce.saga.entity.SagaStatus;
import com.ecommerce.saga.repository.SagaStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SagaOrchestratorEngine {

    private final SagaStateRepository sagaRepository;
    private final RestTemplate restTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String NOTIFICATION_TOPIC = "notification-events";

    // Service URL discovery endpoints (forwarded via Spring Cloud Eureka / LoadBalancer)
    private static final String INVENTORY_SERVICE_URL = "http://INVENTORY-SERVICE/api/v1/inventory";
    private static final String PAYMENT_SERVICE_URL = "http://PAYMENT-SERVICE/api/v1/payments";
    private static final String ORDER_SERVICE_URL = "http://ORDER-SERVICE/api/v1/orders";

    @Transactional
    public void executeSaga(OrderCreatedEventDto event) {
        String sagaId = "SAGA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("Starting Orchestrated Saga Execution [" + sagaId + "] for Order: " + event.getOrderNumber());

        SagaState saga = SagaState.builder()
                .sagaId(sagaId)
                .orderNumber(event.getOrderNumber())
                .userId(event.getUserId())
                .totalAmount(event.getTotalAmount())
                .status(SagaStatus.STARTED)
                .build();
        sagaRepository.save(saga);

        try {
            // STEP 2: Reserve Inventory
            for (OrderCreatedEventDto.OrderItemDto item : event.getOrderItems()) {
                Map<String, Object> reservePayload = Map.of(
                        "orderId", event.getOrderNumber(),
                        "sku", item.getSku(),
                        "quantity", item.getQuantity()
                );
                restTemplate.postForEntity(INVENTORY_SERVICE_URL + "/reserve", reservePayload, Map.class);
            }
            saga.setStatus(SagaStatus.INVENTORY_RESERVED);
            sagaRepository.save(saga);

            // STEP 3: Process Payment
            Map<String, Object> paymentPayload = Map.of(
                    "orderId", event.getOrderNumber(),
                    "amount", event.getTotalAmount(),
                    "paymentMode", "CREDIT_CARD",
                    "idempotencyKey", "IDEM-" + event.getOrderNumber()
            );
            ResponseEntity<Map> paymentResp = restTemplate.postForEntity(PAYMENT_SERVICE_URL + "/process", paymentPayload, Map.class);

            if (paymentResp.getBody() == null || !"SUCCESS".equals(paymentResp.getBody().get("status"))) {
                throw new RuntimeException("Payment authorization failed");
            }
            saga.setStatus(SagaStatus.PAYMENT_PROCESSED);
            sagaRepository.save(saga);

            // STEP 4: Confirm Order
            restTemplate.put(ORDER_SERVICE_URL + "/" + event.getOrderNumber() + "/status?status=COMPLETED", null);
            saga.setStatus(SagaStatus.ORDER_CONFIRMED);
            sagaRepository.save(saga);

            // STEP 5: Send Success Notification
            kafkaTemplate.send(NOTIFICATION_TOPIC, event.getOrderNumber(), Map.of(
                    "orderNumber", event.getOrderNumber(),
                    "recipient", "user-" + event.getUserId() + "@ecommerce.com",
                    "subject", "Order Confirmation - " + event.getOrderNumber(),
                    "message", "Your order has been placed successfully!",
                    "type", "ORDER_CONFIRMED"
            ));

        } catch (Exception ex) {
            System.err.println("Saga Error detected on Order [" + event.getOrderNumber() + "]: " + ex.getMessage());
            executeCompensation(saga, event, ex.getMessage());
        }
    }

    private void executeCompensation(SagaState saga, OrderCreatedEventDto event, String failureReason) {
        saga.setStatus(SagaStatus.COMPENSATING);
        saga.setFailureReason(failureReason);
        sagaRepository.save(saga);

        // COMPENSATION STEP A: Release Inventory
        if (event.getOrderItems() != null) {
            for (OrderCreatedEventDto.OrderItemDto item : event.getOrderItems()) {
                try {
                    Map<String, Object> releasePayload = Map.of(
                            "orderId", event.getOrderNumber(),
                            "sku", item.getSku(),
                            "quantity", item.getQuantity()
                    );
                    restTemplate.postForEntity(INVENTORY_SERVICE_URL + "/release", releasePayload, Map.class);
                } catch (Exception e) {
                    System.err.println("Compensation failed on inventory release: " + e.getMessage());
                }
            }
        }

        // COMPENSATION STEP B: Cancel Order
        try {
            restTemplate.put(ORDER_SERVICE_URL + "/" + event.getOrderNumber() + "/status?status=CANCELLED", null);
        } catch (Exception e) {
            System.err.println("Compensation failed on order cancellation: " + e.getMessage());
        }

        // COMPENSATION STEP C: Send Failure Notification
        try {
            kafkaTemplate.send(NOTIFICATION_TOPIC, event.getOrderNumber(), Map.of(
                    "orderNumber", event.getOrderNumber(),
                    "recipient", "user-" + event.getUserId() + "@ecommerce.com",
                    "subject", "Order Failed - " + event.getOrderNumber(),
                    "message", "Your order failed during processing. Reason: " + failureReason,
                    "type", "ORDER_FAILED"
            ));
        } catch (Exception e) {
            System.err.println("Compensation failed on notification emission: " + e.getMessage());
        }

        saga.setStatus(SagaStatus.FAILED);
        sagaRepository.save(saga);
    }
}
