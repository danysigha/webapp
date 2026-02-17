package com.csye6225.reactive_web_service.configuration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

// @Configuration: Loaded when your actual application runs 
// @TestConfiguration: Only loaded when tests run, and only 
// when explicitly imported via @Import(TestContainersConfiguration.class)
// This keeps your test infrastructure (like the Testcontainers 
// PostgreSQL setup) completely separate from your production 
// application.

// With proxyBeanMethods = true (default):
// Spring creates a CGLIB proxy around your configuration class
// Every time you call a @Bean method, Spring intercepts it
// If the bean already exists, Spring returns the cached 
// singleton instead of creating a new instance
// This ensures singleton behavior even if you call 
// the method multiple times

// With proxyBeanMethods = false:
// No CGLIB proxy is created
// Calling a @Bean method directly just executes 
// the method normally
// Faster startup time, less memory overhead
// You're telling Spring: "I won't be calling these 
// @Bean methods directly, so don't bother creating proxies"

@TestConfiguration(proxyBeanMethods = false)
public class TestContainersConfiguration {

    // service connection Indicates that a field or method
    // is a ContainerConnectionSource which provides a service
    // that can be connected to.

    @Bean
    @ServiceConnection
    @SuppressWarnings("resource") // Clear: "Spring handles cleanup of this resource"
    public PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:17"))
                .withDatabaseName(getEnv("TEST_DB_NAME", "test"))
                .withUsername(getEnv("TEST_DB_USER", "test"))
                .withPassword(getEnv("TEST_DB_PASSWORD", "test"))
                .withInitScript("db/migration/V1__initial_schema.sql");
    }

    private String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return value != null ? value : defaultValue;
    }
}