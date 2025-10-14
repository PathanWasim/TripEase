package com.example.travel.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter for logging HTTP requests and responses with correlation IDs
 */
@Component
public class RequestLoggingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Generate or extract correlation ID
        String correlationId = httpRequest.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        // Add correlation ID to MDC for logging
        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
        
        // Add correlation ID to response headers
        httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Log incoming request
            logRequest(httpRequest, correlationId);
            
            // Continue with the request
            chain.doFilter(request, response);
            
            // Log response
            long duration = System.currentTimeMillis() - startTime;
            logResponse(httpRequest, httpResponse, duration, correlationId);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logError(httpRequest, httpResponse, e, duration, correlationId);
            throw e;
        } finally {
            // Clean up MDC
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }

    private void logRequest(HttpServletRequest request, String correlationId) {
        // Skip logging for static resources and actuator endpoints
        String uri = request.getRequestURI();
        if (shouldSkipLogging(uri)) {
            return;
        }

        logger.info("Incoming request: {} {} from {} - User-Agent: {} - Correlation-ID: {}",
                request.getMethod(),
                uri,
                getClientIpAddress(request),
                request.getHeader("User-Agent"),
                correlationId);
        
        // Log query parameters if present
        String queryString = request.getQueryString();
        if (queryString != null && !queryString.isEmpty()) {
            logger.debug("Query parameters: {}", queryString);
        }
    }

    private void logResponse(HttpServletRequest request, HttpServletResponse response, 
                           long duration, String correlationId) {
        String uri = request.getRequestURI();
        if (shouldSkipLogging(uri)) {
            return;
        }

        int status = response.getStatus();
        String logLevel = status >= 400 ? "WARN" : "INFO";
        
        if ("WARN".equals(logLevel)) {
            logger.warn("Request completed: {} {} - Status: {} - Duration: {}ms - Correlation-ID: {}",
                    request.getMethod(), uri, status, duration, correlationId);
        } else {
            logger.info("Request completed: {} {} - Status: {} - Duration: {}ms - Correlation-ID: {}",
                    request.getMethod(), uri, status, duration, correlationId);
        }
    }

    private void logError(HttpServletRequest request, HttpServletResponse response, 
                         Exception e, long duration, String correlationId) {
        String uri = request.getRequestURI();
        if (shouldSkipLogging(uri)) {
            return;
        }

        logger.error("Request failed: {} {} - Duration: {}ms - Error: {} - Correlation-ID: {}",
                request.getMethod(), uri, duration, e.getMessage(), correlationId, e);
    }

    private boolean shouldSkipLogging(String uri) {
        return uri.startsWith("/css/") || 
               uri.startsWith("/js/") || 
               uri.startsWith("/images/") ||
               uri.startsWith("/favicon.ico") ||
               uri.startsWith("/actuator/health") ||
               uri.startsWith("/actuator/prometheus");
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}