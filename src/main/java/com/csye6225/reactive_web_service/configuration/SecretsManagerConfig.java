package com.csye6225.reactive_web_service.configuration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

/**
 * Configuration to fetch database credentials from AWS Secrets Manager at startup.
 * 
 * Uses the IAM instance profile attached to the EC2 instance for authentication.
 * Credentials are never stored on disk—only the secret ID is in the environment.
 * 
 * Required environment variables:
 * - DB_SECRET_ID: The AWS Secrets Manager secret ID/name (e.g., "prod/db/creds")
 * - AWS_REGION: AWS region where the secret is stored (optional, defaults to us-east-1)
 * 
 * Expected secret format (JSON):
 * {
 *   "username": "dbuser",
 *   "password": "securepassword",
 *   "host": "db.example.com",
 *   "port": 5432,
 *   "dbname": "mydb"
 * }
 */
@Slf4j
@Configuration
@Profile("!test")
@ConditionalOnProperty(name = "db.secrets.enabled", havingValue = "true", matchIfMissing = false)
public class SecretsManagerConfig {

    @Value("${db.secret-id:}")
    private String dbSecretId;

    @Value("${aws.region:us-east-1}")
    private String awsRegion;

    /**
     * This method runs after Spring creates the bean but before the app is fully ready.
     * We verify that the secret can be fetched to fail fast if there are configuration issues.
     */
    @PostConstruct
    public void validateSecretsConfiguration() {
        if (dbSecretId == null || dbSecretId.trim().isEmpty()) {
            log.warn("DB_SECRET_ID not configured. Secrets Manager will not be used for database credentials.");
            return;
        }

        try {
            log.info("Validating AWS Secrets Manager configuration...");
            fetchDatabaseCredentials();
            log.info("✓ Successfully connected to AWS Secrets Manager and retrieved database credentials");
        } catch (Exception e) {
            log.error("✗ Failed to fetch database credentials from Secrets Manager. " +
                    "Ensure IAM instance profile has 'secretsmanager:GetSecretValue' permission.", e);
            throw new RuntimeException("Failed to initialize Secrets Manager configuration", e);
        }
    }

    /**
     * Fetches the database credentials from AWS Secrets Manager.
     * Uses DefaultCredentialsProvider which automatically detects:
     * - Environment variables (AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY)
     * - IAM instance profile (EC2 metadata endpoint)
     * - Other credential sources in the chain
     * 
     * @return Parsed JSON credentials from Secrets Manager
     */
    public SecretsManagerCredentials fetchDatabaseCredentials() {
        if (dbSecretId == null || dbSecretId.trim().isEmpty()) {
            throw new IllegalStateException("DB_SECRET_ID environment variable is not set");
        }

        try (SecretsManagerClient client = SecretsManagerClient.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build()) {

            GetSecretValueRequest request = GetSecretValueRequest.builder()
                    .secretId(dbSecretId)
                    .build();

            GetSecretValueResponse response = client.getSecretValue(request);
            String secretString = response.secretString();

            ObjectMapper mapper = new ObjectMapper();
            JsonNode secretJson = mapper.readTree(secretString);

            SecretsManagerCredentials credentials = SecretsManagerCredentials.builder()
                    .username(secretJson.get("username").asText())
                    .password(secretJson.get("password").asText())
                    .host(secretJson.get("host").asText())
                    .port(secretJson.get("port").asInt(5432))
                    .dbname(secretJson.get("dbname").asText())
                    .build();

            log.debug("Successfully fetched credentials for user: {}", credentials.getUsername());
            return credentials;

        } catch (Exception e) {
            log.error("Failed to fetch secret '{}' from Secrets Manager", dbSecretId, e);
            throw new RuntimeException("Unable to fetch database credentials from Secrets Manager", e);
        }
    }

    /**
     * Simple POJO to hold database credentials.
     * These are fetched from Secrets Manager and held only in memory.
     */
    @lombok.Data
    @lombok.Builder
    public static class SecretsManagerCredentials {
        private String username;
        private String password;
        private String host;
        private int port;
        private String dbname;

        /**
         * Constructs the JDBC URL from the components.
         * @return JDBC connection string
         */
        public String getJdbcUrl() {
            return String.format("jdbc:postgresql://%s:%d/%s", host, port, dbname);
        }
    }
}
