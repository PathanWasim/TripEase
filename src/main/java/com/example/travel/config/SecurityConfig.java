package com.example.travel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;


/**
 * Security configuration for the Travel Management System.
 * Implements CSRF protection, security headers, and input sanitization.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configure security filter chain with CSRF protection and security headers
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Configure authorization
            .authorizeHttpRequests(authz -> authz
                // Public resources
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                .requestMatchers("/h2-console/**").permitAll() // Allow H2 console in development
                .requestMatchers("/actuator/health").permitAll() // Allow health checks
                
                // All other requests require authentication (disabled for now)
                .anyRequest().permitAll()
            )
            
            // Configure CSRF protection
            .csrf(csrf -> csrf
                .csrfTokenRepository(org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse())
                .ignoringRequestMatchers("/h2-console/**") // Disable CSRF for H2 console
                .ignoringRequestMatchers("/actuator/**") // Disable CSRF for actuator endpoints
            )
            
            // Configure security headers
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.deny()) // Prevent clickjacking
                .contentTypeOptions(Customizer.withDefaults()) // Prevent MIME sniffing
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000) // 1 year
                    .includeSubDomains(true)
                )
            )
            
            // Configure session management
            .sessionManagement(session -> session
                .sessionFixation().migrateSession() // Prevent session fixation attacks
                .invalidSessionUrl("/")
                .maximumSessions(1) // Limit concurrent sessions
                .maxSessionsPreventsLogin(false) // Allow new login to invalidate old session
            );

        return http.build();
    }

    /**
     * Configure additional security headers via custom filter
     */
    @Bean
    public SecurityHeadersFilter securityHeadersFilter() {
        return new SecurityHeadersFilter();
    }
}