package com.csye6225.reactive_web_service;

import com.csye6225.reactive_web_service.configuration.TestContainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestContainersConfiguration.class)
public class BaseIntegrationTest {

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.base-url", () -> "http://localhost:8080");
        // registry.add("jwt.key", () -> "test-jwt-secret-key-for-testing-purposes-only");
    }
}
