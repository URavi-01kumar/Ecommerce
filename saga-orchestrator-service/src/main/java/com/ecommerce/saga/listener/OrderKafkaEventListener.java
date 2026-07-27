package com.ecommerce.saga.listener;

import com.ecommerce.saga.dto.OrderCreatedEventDto;
import com.ecommerce.saga.orchestrator.SagaOrchestratorEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderKafkaEventListener {

    private final SagaOrchestratorEngine sagaEngine;

    @KafkaListener(topics = "order-created-events", groupId = "saga-orchestrator-group")
    public void consumeOrderCreatedEvent(OrderCreatedEventDto event) {
        System.out.println("Saga Orchestrator Received Order Created Event: " + event.getOrderNumber());
        sagaEngine.executeSaga(event);
    }
}
