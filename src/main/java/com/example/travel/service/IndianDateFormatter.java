package com.example.travel.service;

import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility component for formatting dates according to Indian preferences.
 * Uses DD/MM/YYYY format which is commonly used in India.
 */
@Component
public class IndianDateFormatter {
    
    private static final DateTimeFormatter INDIAN_DATE_FORMAT = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    private static final DateTimeFormatter INDIAN_DATETIME_FORMAT = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    private static final DateTimeFormatter INDIAN_DATE_DISPLAY_FORMAT = 
        DateTimeFormatter.ofPattern("dd MMM yyyy");
    
    private static final DateTimeFormatter INDIAN_MONTH_YEAR_FORMAT = 
        DateTimeFormatter.ofPattern("MMM yyyy");
    
    /**
     * Format date in Indian DD/MM/YYYY format
     * @param date The date to format
     * @return Formatted date string or empty string if null
     */
    public String formatDate(LocalDate date) {
        return date != null ? date.format(INDIAN_DATE_FORMAT) : "";
    }
    
    /**
     * Format datetime in Indian DD/MM/YYYY HH:mm format
     * @param dateTime The datetime to format
     * @return Formatted datetime string or empty string if null
     */
    public String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(INDIAN_DATETIME_FORMAT) : "";
    }
    
    /**
     * Format date for display purposes (e.g., "15 Jan 2024")
     * @param date The date to format
     * @return Formatted display date string
     */
    public String formatDateForDisplay(LocalDate date) {
        return date != null ? date.format(INDIAN_DATE_DISPLAY_FORMAT) : "";
    }
    
    /**
     * Format month and year for display (e.g., "Jan 2024")
     * @param date The date to format
     * @return Formatted month-year string
     */
    public String formatMonthYear(LocalDate date) {
        return date != null ? date.format(INDIAN_MONTH_YEAR_FORMAT) : "";
    }
    
    /**
     * Parse date string in Indian DD/MM/YYYY format
     * @param dateString The date string to parse
     * @return LocalDate object or null if parsing fails
     */
    public LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDate.parse(dateString.trim(), INDIAN_DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    
    /**
     * Parse datetime string in Indian DD/MM/YYYY HH:mm format
     * @param dateTimeString The datetime string to parse
     * @return LocalDateTime object or null if parsing fails
     */
    public LocalDateTime parseDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDateTime.parse(dateTimeString.trim(), INDIAN_DATETIME_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    
    /**
     * Check if date string is in valid Indian format
     * @param dateString The date string to validate
     * @return true if valid format
     */
    public boolean isValidDateFormat(String dateString) {
        return parseDate(dateString) != null;
    }
    
    /**
     * Get the Indian date format pattern
     * @return The date format pattern string
     */
    public String getDateFormatPattern() {
        return "dd/MM/yyyy";
    }
    
    /**
     * Get the Indian datetime format pattern
     * @return The datetime format pattern string
     */
    public String getDateTimeFormatPattern() {
        return "dd/MM/yyyy HH:mm";
    }
}