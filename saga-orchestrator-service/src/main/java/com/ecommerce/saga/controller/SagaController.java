package com.ecommerce.saga.controller;

import com.ecommerce.saga.entity.SagaState;
import com.ecommerce.saga.exception.ResourceNotFoundException;
import com.ecommerce.saga.repository.SagaStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/saga")
@RequiredArgsConstructor
public class SagaController {

    private final SagaStateRepository sagaRepository;

    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<SagaState> getSagaByOrderNumber(@PathVariable("orderNumber") String orderNumber) {
        SagaState saga = sagaRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Saga record not found for order: " + orderNumber));
        return ResponseEntity.ok(saga);
    }

    @GetMapping("/{sagaId}")
    public ResponseEntity<SagaState> getSagaBySagaId(@PathVariable("sagaId") String sagaId) {
        SagaState saga = sagaRepository.findBySagaId(sagaId)
                .orElseThrow(() -> new ResourceNotFoundException("Saga record not found for ID: " + sagaId));
        return ResponseEntity.ok(saga);
    }
}
