package com.example.travel.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.boot.actuate.info.InfoEndpoint;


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


}