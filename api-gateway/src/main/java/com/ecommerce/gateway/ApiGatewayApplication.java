package com.ecommerce.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Spring Cloud Gateway - Edge Service Router & API Gateway.
 * 
 * Provides centralized entry point for all client requests, dynamic Eureka-based routing,
 * rate limiting, CORS configuration, and Resilience4j circuit breaker fallback handling.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
