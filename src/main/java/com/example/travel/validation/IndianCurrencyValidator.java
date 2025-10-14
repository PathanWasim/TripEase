package com.example.travel.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;

/**
 * Validator for Indian currency amounts.
 * Validates that amounts are positive, within reasonable limits, and properly formatted.
 */
public class IndianCurrencyValidator implements ConstraintValidator<ValidIndianCurrency, BigDecimal> {
    
    private double min;
    private double max;
    private boolean allowZero;
    
    @Override
    public void initialize(ValidIndianCurrency constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
        this.allowZero = constraintAnnotation.allowZero();
    }
    
    @Override
    public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
        // Allow null values - let @NotNull handle null validation
        if (value == null) {
            return true;
        }
        
        // Check if zero is allowed
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            if (!allowZero) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Amount must be greater than ₹0")
                       .addConstraintViolation();
                return false;
            }
            return true;
        }
        
        // Check if value is negative
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Amount cannot be negative")
                   .addConstraintViolation();
            return false;
        }
        
        // Check minimum value
        BigDecimal minValue = new BigDecimal(String.valueOf(min));
        if (value.compareTo(minValue) < 0) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Amount must be at least ₹" + min)
                   .addConstraintViolation();
            return false;
        }
        
        // Check maximum value (₹10 crores default)
        BigDecimal maxValue = new BigDecimal(String.valueOf(max));
        if (value.compareTo(maxValue) > 0) {
            context.disableDefaultConstraintViolation();
            String maxFormatted = formatLargeAmount(maxValue);
            context.buildConstraintViolationWithTemplate("Amount cannot exceed " + maxFormatted)
                   .addConstraintViolation();
            return false;
        }
        
        // Check decimal places (should not exceed 2 for currency)
        if (value.scale() > 2) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Amount cannot have more than 2 decimal places")
                   .addConstraintViolation();
            return false;
        }
        
        return true;
    }
    
    /**
     * Format large amounts for error messages
     */
    private String formatLargeAmount(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("10000000")) >= 0) {
            BigDecimal crores = amount.divide(new BigDecimal("10000000"));
            return "₹" + crores + " crore" + (crores.compareTo(BigDecimal.ONE) > 0 ? "s" : "");
        } else if (amount.compareTo(new BigDecimal("100000")) >= 0) {
            BigDecimal lakhs = amount.divide(new BigDecimal("100000"));
            return "₹" + lakhs + " lakh" + (lakhs.compareTo(BigDecimal.ONE) > 0 ? "s" : "");
        } else {
            return "₹" + amount;
        }
    }
}