package com.example.travel.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuator.health.Health;
import org.springframework.boot.actuator.health.HealthIndicator;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Custom health indicator for database connectivity and status.
 * Provides detailed information about database health for monitoring.
 */
@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthIndicator.class);

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    @Autowired
    public DatabaseHealthIndicator(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        try {
            // Test basic connectivity
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            
            if (result != null && result == 1) {
                return buildHealthyStatus();
            } else {
                return Health.down()
                        .withDetail("error", "Database query returned unexpected result")
                        .build();
            }
        } catch (DataAccessException e) {
            logger.error("Database health check failed", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .withDetail("errorClass", e.getClass().getSimpleName())
                    .build();
        }
    }

    private Health buildHealthyStatus() {
        Health.Builder builder = Health.up();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Add database information
            builder.withDetail("database", metaData.getDatabaseProductName())
                   .withDetail("version", metaData.getDatabaseProductVersion())
                   .withDetail("driver", metaData.getDriverName())
                   .withDetail("driverVersion", metaData.getDriverVersion())
                   .withDetail("url", metaData.getURL())
                   .withDetail("username", metaData.getUserName());
            
            // Add connection pool information if available
            addConnectionPoolInfo(builder);
            
            // Add table count
            addTableCount(builder);
            
        } catch (SQLException e) {
            logger.warn("Could not retrieve database metadata", e);
            builder.withDetail("metadataError", e.getMessage());
        }
        
        return builder.build();
    }

    private void addConnectionPoolInfo(Health.Builder builder) {
        try {
            // Try to get HikariCP information
            if (dataSource.getClass().getName().contains("HikariDataSource")) {
                // Use reflection to get pool stats if available
                builder.withDetail("connectionPool", "HikariCP");
                // Additional pool metrics could be added here
            }
        } catch (Exception e) {
            logger.debug("Could not retrieve connection pool information", e);
        }
    }

    private void addTableCount(Health.Builder builder) {
        try {
            Integer tripCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM trips", Integer.class);
            builder.withDetail("tripCount", tripCount);
        } catch (DataAccessException e) {
            logger.debug("Could not retrieve trip count", e);
            builder.withDetail("tripCountError", "Table may not exist yet");
        }
    }
}