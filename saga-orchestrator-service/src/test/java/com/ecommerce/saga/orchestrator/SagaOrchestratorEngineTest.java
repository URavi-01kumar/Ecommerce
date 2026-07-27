package com.ecommerce.saga.orchestrator;

import com.ecommerce.saga.dto.OrderCreatedEventDto;
import com.ecommerce.saga.entity.SagaState;
import com.ecommerce.saga.entity.SagaStatus;
import com.ecommerce.saga.repository.SagaStateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SagaOrchestratorEngineTest {

    @Mock
    private SagaStateRepository sagaRepository;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private SagaOrchestratorEngine sagaEngine;

    private OrderCreatedEventDto sampleEvent;

    @BeforeEach
    void setUp() {
        sampleEvent = OrderCreatedEventDto.builder()
                .orderNumber("ORD-9090")
                .userId(500L)
                .totalAmount(new BigDecimal("199.99"))
                .orderItems(List.of(
                        OrderCreatedEventDto.OrderItemDto.builder()
                                .sku("SKU-99")
                                .price(new BigDecimal("199.99"))
                                .quantity(1)
                                .build()
                ))
                .build();
    }

    @Test
    void executeSaga_ShouldCompleteFullWorkflow_WhenAllMicroservicesSucceed() {
        when(sagaRepository.save(any(SagaState.class))).thenAnswer(i -> i.getArguments()[0]);
        when(restTemplate.postForEntity(contains("/inventory/reserve"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true)));
        when(restTemplate.postForEntity(contains("/payments/process"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("status", "SUCCESS")));

        sagaEngine.executeSaga(sampleEvent);

        verify(restTemplate, times(1)).put(contains("/status?status=COMPLETED"), eq(null));
        verify(kafkaTemplate, times(1)).send(eq("notification-events"), eq("ORD-9090"), any());
    }

    @Test
    void executeSaga_ShouldTriggerCompensation_WhenPaymentFails() {
        when(sagaRepository.save(any(SagaState.class))).thenAnswer(i -> i.getArguments()[0]);
        when(restTemplate.postForEntity(contains("/inventory/reserve"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true)));
        when(restTemplate.postForEntity(contains("/payments/process"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("status", "FAILED")));

        sagaEngine.executeSaga(sampleEvent);

        verify(restTemplate, times(1)).postForEntity(contains("/inventory/release"), any(), eq(Map.class));
        verify(restTemplate, times(1)).put(contains("/status?status=CANCELLED"), eq(null));
    }
}
