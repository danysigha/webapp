package com.csye6225.reactive_web_service.configuration;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

/**
 * Datasource configuration that uses credentials from AWS Secrets Manager.
 * 
 * This configuration:
 * 1. Fetches the secret ID from the DB_SECRET_ID environment variable
 * 2. Calls SecretsManagerConfig to retrieve credentials from AWS Secrets Manager
 * 3. Creates a HikariCP datasource with the fetched credentials
 * 4. Ensures credentials are never written to disk or logs
 */
@Slf4j
@Configuration
@Profile("!test")
public class SecretsManagerDatasourceConfig {

    /**
     * Creates a datasource configured with credentials from AWS Secrets Manager.
     * This bean is only created if 'db.secrets.enabled' is set to true.
     *
     * @param secretsManagerConfig the secrets manager configuration
     * @return configured HikariCP datasource
     */
    @Bean
    @Primary
    @ConditionalOnProperty(name = "db.secrets.enabled", havingValue = "true", matchIfMissing = false)
    public DataSource secretsManagerDataSource(SecretsManagerConfig secretsManagerConfig) {
        log.info("Initializing datasource with credentials from AWS Secrets Manager...");

        SecretsManagerConfig.SecretsManagerCredentials credentials = secretsManagerConfig.fetchDatabaseCredentials();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(credentials.getJdbcUrl());
        config.setUsername(credentials.getUsername());
        config.setPassword(credentials.getPassword());
        
        // HikariCP configuration
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setDriverClassName("org.postgresql.Driver");

        // Don't log credentials
        log.info("✓ HikariCP datasource configured with credentials from Secrets Manager");
        return new HikariDataSource(config);
    }
}
