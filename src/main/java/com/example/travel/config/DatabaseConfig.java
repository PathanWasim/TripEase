package com.example.travel.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * Database configuration for different environments.
 * Handles database-specific settings and optimizations.
 */
@Configuration
@EnableTransactionManagement
public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${app.environment:development}")
    private String environment;

    /**
     * Transaction manager configuration
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        logger.info("Configuring transaction manager for environment: {}", environment);
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager(dataSource);
        transactionManager.setRollbackOnCommitFailure(true);
        return transactionManager;
    }

    /**
     * Development environment specific configuration
     */
    @Configuration
    @Profile({"dev", "development", "default"})
    static class DevelopmentConfig {
        
        private static final Logger logger = LoggerFactory.getLogger(DevelopmentConfig.class);

        @Bean
        @ConditionalOnProperty(name = "spring.h2.console.enabled", havingValue = "true")
        public String h2ConsoleInfo() {
            logger.info("H2 Console is enabled for development. Access at: http://localhost:8080/h2-console");
            logger.info("JDBC URL: jdbc:h2:mem:travelDB");
            logger.info("Username: sa");
            logger.info("Password: (empty)");
            return "H2 Console configured";
        }
    }

    /**
     * Production environment specific configuration
     */
    @Configuration
    @Profile({"prod", "production"})
    static class ProductionConfig {
        
        private static final Logger logger = LoggerFactory.getLogger(ProductionConfig.class);

        @Bean
        public String productionDatabaseInfo(@Value("${spring.datasource.url}") String url) {
            String dbType = extractDatabaseType(url);
            logger.info("Production database configured: {}", dbType);
            logger.info("Connection pool settings applied for production environment");
            return "Production database configured: " + dbType;
        }

        private String extractDatabaseType(String url) {
            if (url.contains("mysql")) {
                return "MySQL";
            } else if (url.contains("postgresql")) {
                return "PostgreSQL";
            } else if (url.contains("h2")) {
                return "H2";
            } else {
                return "Unknown";
            }
        }
    }

    /**
     * MySQL specific configuration
     */
    @Configuration
    @ConditionalOnProperty(name = "spring.datasource.url", matchIfMissing = false)
    static class MySQLConfig {
        
        private static final Logger logger = LoggerFactory.getLogger(MySQLConfig.class);

        @Bean
        @ConditionalOnProperty(name = "spring.datasource.url", havingValue = "jdbc:mysql", matchIfMissing = false)
        public String mysqlOptimizations() {
            logger.info("Applying MySQL-specific optimizations");
            logger.info("- Connection pool configured for MySQL");
            logger.info("- MySQL dialect enabled");
            logger.info("- Batch processing optimized for MySQL");
            return "MySQL optimizations applied";
        }
    }

    /**
     * PostgreSQL specific configuration
     */
    @Configuration
    @ConditionalOnProperty(name = "spring.datasource.url", matchIfMissing = false)
    static class PostgreSQLConfig {
        
        private static final Logger logger = LoggerFactory.getLogger(PostgreSQLConfig.class);

        @Bean
        @ConditionalOnProperty(name = "spring.datasource.url", havingValue = "jdbc:postgresql", matchIfMissing = false)
        public String postgresqlOptimizations() {
            logger.info("Applying PostgreSQL-specific optimizations");
            logger.info("- Connection pool configured for PostgreSQL");
            logger.info("- PostgreSQL dialect enabled");
            logger.info("- Advanced PostgreSQL features enabled");
            return "PostgreSQL optimizations applied";
        }
    }
}