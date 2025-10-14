package com.example.travel.service;

import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.regex.Pattern;

/**
 * Service for sanitizing user input to prevent XSS and injection attacks.
 * Provides methods to clean and validate user-provided data.
 */
@Service
public class InputSanitizationService {

    // Patterns for detecting potentially malicious input
    private static final Pattern SCRIPT_PATTERN = Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern HTML_PATTERN = Pattern.compile("<[^>]+>");
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile("('.+(\\-\\-|;|\\||\\*|%))|(\\b(select|insert|update|delete|drop|create|alter|exec|execute|union|script)\\b)", Pattern.CASE_INSENSITIVE);
    private static final Pattern XSS_PATTERN = Pattern.compile("(javascript:|vbscript:|onload=|onerror=|onclick=|onmouseover=)", Pattern.CASE_INSENSITIVE);

    /**
     * Sanitize text input by removing HTML tags and encoding special characters
     */
    public String sanitizeText(String input) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }

        // Remove script tags
        String sanitized = SCRIPT_PATTERN.matcher(input).replaceAll("");
        
        // Remove HTML tags
        sanitized = HTML_PATTERN.matcher(sanitized).replaceAll("");
        
        // HTML encode remaining content
        sanitized = HtmlUtils.htmlEscape(sanitized);
        
        // Trim whitespace
        sanitized = sanitized.trim();
        
        return sanitized;
    }

    /**
     * Sanitize destination input with specific rules for travel destinations
     */
    public String sanitizeDestination(String destination) {
        if (destination == null || destination.trim().isEmpty()) {
            return destination;
        }

        // Basic sanitization
        String sanitized = sanitizeText(destination);
        
        // Remove excessive whitespace
        sanitized = sanitized.replaceAll("\\s+", " ");
        
        // Remove leading/trailing punctuation except valid ones
        sanitized = sanitized.replaceAll("^[^a-zA-Z0-9]+|[^a-zA-Z0-9.,\\-'\\s]+$", "");
        
        return sanitized;
    }

    /**
     * Check if input contains potentially malicious content
     */
    public boolean containsMaliciousContent(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }

        String lowerInput = input.toLowerCase();
        
        // Check for script tags
        if (SCRIPT_PATTERN.matcher(input).find()) {
            return true;
        }
        
        // Check for XSS patterns
        if (XSS_PATTERN.matcher(lowerInput).find()) {
            return true;
        }
        
        // Check for SQL injection patterns
        if (SQL_INJECTION_PATTERN.matcher(lowerInput).find()) {
            return true;
        }
        
        return false;
    }

    /**
     * Validate and sanitize search query input
     */
    public String sanitizeSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return query;
        }

        // Check for malicious content first
        if (containsMaliciousContent(query)) {
            throw new IllegalArgumentException("Invalid search query detected");
        }

        // Basic sanitization
        String sanitized = sanitizeText(query);
        
        // Limit length for search queries
        if (sanitized.length() > 100) {
            sanitized = sanitized.substring(0, 100);
        }
        
        return sanitized;
    }

    /**
     * Sanitize numeric input (for costs, IDs, etc.)
     */
    public String sanitizeNumericInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }

        // Remove all non-numeric characters except decimal point and minus sign
        String sanitized = input.replaceAll("[^0-9.\\-]", "");
        
        // Ensure only one decimal point
        int decimalIndex = sanitized.indexOf('.');
        if (decimalIndex != -1) {
            String beforeDecimal = sanitized.substring(0, decimalIndex + 1);
            String afterDecimal = sanitized.substring(decimalIndex + 1).replaceAll("\\.", "");
            sanitized = beforeDecimal + afterDecimal;
        }
        
        // Ensure minus sign is only at the beginning
        if (sanitized.contains("-")) {
            boolean startsWithMinus = sanitized.startsWith("-");
            sanitized = sanitized.replaceAll("-", "");
            if (startsWithMinus) {
                sanitized = "-" + sanitized;
            }
        }
        
        return sanitized;
    }

    /**
     * Sanitize date input
     */
    public String sanitizeDateInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }

        // Remove all non-numeric characters except hyphens
        String sanitized = input.replaceAll("[^0-9\\-]", "");
        
        // Basic format validation (YYYY-MM-DD)
        if (sanitized.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return sanitized;
        }
        
        return input; // Return original if doesn't match expected format
    }

    /**
     * Comprehensive input sanitization for Trip objects
     */
    public void sanitizeTripInput(com.example.travel.model.Trip trip) {
        if (trip == null) {
            return;
        }

        // Sanitize destination
        if (trip.getDestination() != null) {
            String sanitizedDestination = sanitizeDestination(trip.getDestination());
            trip.setDestination(sanitizedDestination);
        }
    }

    /**
     * Rate limiting check for input validation (simple implementation)
     */
    private static final java.util.Map<String, java.util.concurrent.atomic.AtomicInteger> requestCounts = 
        new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<String, Long> lastRequestTime = 
        new java.util.concurrent.ConcurrentHashMap<>();

    public boolean isRateLimited(String clientId) {
        long currentTime = System.currentTimeMillis();
        long lastTime = lastRequestTime.getOrDefault(clientId, 0L);
        
        // Reset counter if more than 1 minute has passed
        if (currentTime - lastTime > 60000) {
            requestCounts.put(clientId, new java.util.concurrent.atomic.AtomicInteger(0));
            lastRequestTime.put(clientId, currentTime);
        }
        
        int count = requestCounts.computeIfAbsent(clientId, k -> new java.util.concurrent.atomic.AtomicInteger(0))
                                 .incrementAndGet();
        
        // Allow maximum 100 requests per minute
        return count > 100;
    }
}