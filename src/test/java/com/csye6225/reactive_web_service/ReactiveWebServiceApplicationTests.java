package com.csye6225.reactive_web_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ReactiveWebServiceApplicationTests extends BaseIntegrationTest {

    // simple smoke test to make sure we can load the
    // Spring Application Context IoC container.

    // It's checking that:
    // All the beans can be created without errors
    // The configuration is valid
    // Dependencies can be properly injected
    // No circular dependencies exist
    // The application can actually start up

    @Test
    void contextLoads() {
    }
}