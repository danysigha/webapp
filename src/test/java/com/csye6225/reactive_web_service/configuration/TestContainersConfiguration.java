package com.csye6225.reactive_web_service.configuration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.testcontainers.containers.localstack.LocalStackContainer;
import org.testcontainers.containers.localstack.LocalStackContainer.Service;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sns.SnsClient;

// @Configuration: Loaded when your actual application runs 
// @TestConfiguration: Only loaded when tests run, and only 
// when explicitly imported via @Import(TestContainersConfiguration.class)
// This keeps your test infrastructure (like the Testcontainers 
// PostgreSQL setup) completely separate from your production 
// application.

@TestConfiguration(proxyBeanMethods = false)
public class TestContainersConfiguration {

    @Bean
    @ServiceConnection
    @SuppressWarnings("resource") // Clear: "Spring handles cleanup of this resource"
    public PostgreSQLContainer postgresContainer() {
        // Uses a combined test schema that mirrors the full Flyway migration history
        // (V1 + V2 + V3). Flyway is disabled in the test profile; this script initialises
        // the container with every table the JPA entities expect so that
        // ddl-auto=validate succeeds.
        return new PostgreSQLContainer(DockerImageName.parse("postgres:17"))
                .withDatabaseName("testdb")
                .withUsername("testuser")
                .withPassword("testpass")
                .withInitScript("db/migration/test_schema.sql");
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    @SuppressWarnings("resource")
    public LocalStackContainer localStack() {
        return new LocalStackContainer(DockerImageName.parse("localstack/localstack:3"))
                .withServices(Service.S3, Service.SNS);
    }

    @Bean
    @Primary
    public S3Client testS3Client(LocalStackContainer localStack) {
        S3Client client = S3Client.builder()
                .region(Region.US_EAST_1)
                .endpointOverride(localStack.getEndpoint())
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test", "test")))
                .build();
        // Pre-create the test bucket used in integration tests
        client.createBucket(r -> r.bucket("test-bucket"));
        return client;
    }

    @Bean
    @Primary
    public SnsClient testSnsClient(LocalStackContainer localStack) {
        return SnsClient.builder()
                .region(Region.US_EAST_1)
                .endpointOverride(localStack.getEndpoint())
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test", "test")))
                .build();
    }
}
