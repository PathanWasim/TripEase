package com.example.travel.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.boot.actuate.info.InfoEndpoint;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Configuration for application monitoring and metrics
 */
@Configuration
public class MonitoringConfig {

    /**
     * Enable @Timed annotation support for method-level metrics
     */
    @Bean
    public TimedAspect timedAspect(MeterRegistry registry) {
        return new TimedAspect(registry);
    }

    /**
     * Custom health indicator for database connectivity
     */
    @Bean
    public HealthIndicator databaseHealthIndicator(DataSource dataSource) {
        return new DatabaseHealthIndicator(dataSource);
    }

    /**
     * Custom info contributor for application information
     */
    @Bean
    public InfoContributor customInfoContributor() {
        return builder -> {
            builder.withDetail("app", Map.of(
                "name", "Travel Management System",
                "version", "1.0.0",
                "description", "Personal travel tracking and management application",
                "startup-time", LocalDateTime.now().toString()
            ));
            builder.withDetail("features", Map.of(
                "trip-management", "CRUD operations for travel records",
                "search-filter", "Advanced search and filtering capabilities",
                "dashboard", "Statistics and analytics dashboard",
                "export", "CSV export functionality",
                "security", "CSRF protection and input sanitization"
            ));
        };
    }

    /**
     * Custom database health indicator implementation
     */
    public static class DatabaseHealthIndicator implements HealthIndicator {
        private final DataSource dataSource;

        public DatabaseHealthIndicator(DataSource dataSource) {
            this.dataSource = dataSource;
        }

        @Override
        public Health health() {
            try (Connection connection = dataSource.getConnection()) {
                if (connection.isValid(1)) {
                    return Health.up()
                            .withDetail("database", "Available")
                            .withDetail("connection-timeout", "1 second")
                            .build();
                } else {
                    return Health.down()
                            .withDetail("database", "Connection validation failed")
                            .build();
                }
            } catch (SQLException e) {
                return Health.down()
                        .withDetail("database", "Connection failed")
                        .withDetail("error", e.getMessage())
                        .build();
            }
        }
    }
}