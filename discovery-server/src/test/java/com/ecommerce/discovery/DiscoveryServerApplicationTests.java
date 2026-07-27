package com.ecommerce.discovery;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class DiscoveryServerApplicationTests {

    @Test
    void contextLoads() {
        // Ensures Eureka Server Spring Context initializes cleanly without errors
    }
}
