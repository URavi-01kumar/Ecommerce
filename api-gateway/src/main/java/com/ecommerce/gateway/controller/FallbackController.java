package com.ecommerce.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Fallback Controller for Resilience4j Circuit Breaker.
 * 
 * Invoked when downstream microservices (Order, Payment, Inventory, etc.)
 * are unresponsive or timing out.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/services")
    public Mono<ResponseEntity<Map<String, Object>>> genericServiceFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "success", false,
                        "message", "The requested microservice is currently unavailable or timing out. Circuit breaker triggered.",
                        "timestamp", LocalDateTime.now().toString()
                )));
    }
}
