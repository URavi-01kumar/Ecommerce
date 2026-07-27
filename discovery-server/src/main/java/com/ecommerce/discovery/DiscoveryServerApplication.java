package com.ecommerce.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service Registry (Eureka Server) for Centralized Dynamic Service Discovery.
 * 
 * Enables microservices to dynamically register themselves at startup
 * and allows API Gateway / inter-service clients (Feign/WebClient) to look up endpoints
 * dynamically without hardcoded hostnames or ports.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
