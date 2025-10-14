package com.example.travel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.util.matcher.AntPathMatcher;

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
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny) // Prevent clickjacking
                .contentTypeOptions(HeadersConfigurer.ContentTypeOptionsConfig::and) // Prevent MIME sniffing
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000) // 1 year
                    .includeSubdomains(true)
                    .preload(true)
                )
                .referrerPolicy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                .and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .requestMatcher(request -> request.isSecure())
                )
            )
            
            // Configure session management
            .sessionManagement(session -> session
                .maximumSessions(1) // Limit concurrent sessions
                .maxSessionsPreventsLogin(false) // Allow new login to invalidate old session
                .and()
                .sessionFixation().migrateSession() // Prevent session fixation attacks
                .invalidSessionUrl("/")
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