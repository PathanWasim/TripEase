package com.example.travel.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Validation annotation for Indian currency amounts.
 * Validates that the amount is positive and within reasonable limits for INR.
 */
@Documented
@Constraint(validatedBy = IndianCurrencyValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIndianCurrency {
    
    String message() default "Invalid Indian currency amount";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Minimum allowed amount (default: ₹1)
     */
    double min() default 1.0;
    
    /**
     * Maximum allowed amount (default: ₹10 crores)
     */
    double max() default 100000000.0;
    
    /**
     * Whether to allow zero values
     */
    boolean allowZero() default false;
}