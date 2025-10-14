package com.example.travel.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Service for formatting and handling Indian currency (INR) with proper localization.
 * Supports Indian numbering system including lakhs and crores formatting.
 */
@Service
public class IndianCurrencyService {
    
    private static final String RUPEE_SYMBOL = "₹";
    private static final DecimalFormat INDIAN_FORMAT = new DecimalFormat("#,##,##0.00");
    private static final DecimalFormat INDIAN_FORMAT_NO_DECIMALS = new DecimalFormat("#,##,##0");
    private static final NumberFormat INDIAN_CURRENCY_FORMAT;
    
    // Regex pattern for validating Indian currency input
    private static final Pattern CURRENCY_PATTERN = Pattern.compile("^₹?\\s*[0-9,]+\\.?[0-9]*$");
    
    static {
        INDIAN_CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("hi", "IN"));
        INDIAN_CURRENCY_FORMAT.setCurrency(Currency.getInstance("INR"));
    }
    
    /**
     * Format currency amount with Indian rupee symbol and proper comma placement
     * @param amount The amount to format
     * @return Formatted currency string (e.g., "₹1,25,000.00")
     */
    public String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return RUPEE_SYMBOL + "0.00";
        }
        return RUPEE_SYMBOL + INDIAN_FORMAT.format(amount);
    }
    
    /**
     * Format large amounts using Indian numbering system (lakhs/crores)
     * @param amount The amount to format
     * @return Formatted string with L/Cr suffix for large amounts
     */
    public String formatLargeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return RUPEE_SYMBOL + "0";
        }
        
        // 1 crore = 10,000,000
        if (amount.compareTo(new BigDecimal("10000000")) >= 0) {
            BigDecimal crores = amount.divide(new BigDecimal("10000000"), 2, RoundingMode.HALF_UP);
            return RUPEE_SYMBOL + crores.stripTrailingZeros().toPlainString() + "Cr";
        } 
        // 1 lakh = 100,000
        else if (amount.compareTo(new BigDecimal("100000")) >= 0) {
            BigDecimal lakhs = amount.divide(new BigDecimal("100000"), 2, RoundingMode.HALF_UP);
            return RUPEE_SYMBOL + lakhs.stripTrailingZeros().toPlainString() + "L";
        } 
        else {
            return formatCurrency(amount);
        }
    }
    
    /**
     * Format currency without decimal places
     * @param amount The amount to format
     * @return Formatted currency string without decimals
     */
    public String formatCurrencyWithoutDecimals(BigDecimal amount) {
        if (amount == null) {
            return RUPEE_SYMBOL + "0";
        }
        return RUPEE_SYMBOL + INDIAN_FORMAT_NO_DECIMALS.format(amount);
    }
    
    /**
     * Format amount using Indian comma placement system
     * @param amount The amount to format
     * @return Formatted string with Indian comma placement
     */
    public String formatWithIndianCommas(BigDecimal amount) {
        if (amount == null) {
            return RUPEE_SYMBOL + "0.00";
        }
        return RUPEE_SYMBOL + INDIAN_FORMAT.format(amount);
    }
    
    /**
     * Parse currency input string to BigDecimal
     * @param input The currency string to parse
     * @return BigDecimal value or null if invalid
     */
    public BigDecimal parseCurrencyInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        
        try {
            // Remove rupee symbol and whitespace
            String cleanInput = input.replace(RUPEE_SYMBOL, "").replace(",", "").trim();
            return new BigDecimal(cleanInput);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * Validate if the input string is a valid Indian currency format
     * @param input The string to validate
     * @return true if valid currency format
     */
    public boolean isValidIndianCurrency(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }
        
        // Check pattern match
        if (!CURRENCY_PATTERN.matcher(input.trim()).matches()) {
            return false;
        }
        
        // Try to parse the value
        BigDecimal parsed = parseCurrencyInput(input);
        return parsed != null && parsed.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Format amount specifically for Indian numbering system display
     * @param amount The amount to format
     * @return Formatted string following Indian conventions
     */
    public String formatInIndianSystem(BigDecimal amount) {
        if (amount == null) {
            return RUPEE_SYMBOL + "0";
        }
        
        // Use Indian locale formatting
        return INDIAN_CURRENCY_FORMAT.format(amount).replace("INR", RUPEE_SYMBOL);
    }
    
    /**
     * Get lakhs/crores format for display purposes
     * @param amount The amount to format
     * @return Human-readable format with lakhs/crores
     */
    public String getLakhsCroresFormat(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return "₹0";
        }
        
        if (amount.compareTo(new BigDecimal("10000000")) >= 0) {
            BigDecimal crores = amount.divide(new BigDecimal("10000000"), 1, RoundingMode.HALF_UP);
            return RUPEE_SYMBOL + crores + " crore" + (crores.compareTo(BigDecimal.ONE) > 0 ? "s" : "");
        } else if (amount.compareTo(new BigDecimal("100000")) >= 0) {
            BigDecimal lakhs = amount.divide(new BigDecimal("100000"), 1, RoundingMode.HALF_UP);
            return RUPEE_SYMBOL + lakhs + " lakh" + (lakhs.compareTo(BigDecimal.ONE) > 0 ? "s" : "");
        } else if (amount.compareTo(new BigDecimal("1000")) >= 0) {
            BigDecimal thousands = amount.divide(new BigDecimal("1000"), 1, RoundingMode.HALF_UP);
            return RUPEE_SYMBOL + thousands + " thousand";
        } else {
            return formatCurrency(amount);
        }
    }
    
    /**
     * Check if amount qualifies for lakh/crore formatting
     * @param amount The amount to check
     * @return true if amount should use lakh/crore format
     */
    public boolean shouldUseLakhCroreFormat(BigDecimal amount) {
        return amount != null && amount.compareTo(new BigDecimal("100000")) >= 0;
    }
    
    /**
     * Get the rupee symbol
     * @return The Indian rupee symbol
     */
    public String getRupeeSymbol() {
        return RUPEE_SYMBOL;
    }
}