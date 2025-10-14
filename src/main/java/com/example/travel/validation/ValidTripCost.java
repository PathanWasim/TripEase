package com.example.travel.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom validation annotation for trip cost.
 * Validates that cost is reasonable and within acceptable ranges.
 */
@Documented
@Constraint(validatedBy = TripCostValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTripCost {
    String message() default "Trip cost is not valid";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    
    // Configuration parameters
    double minCost() default 0.01;      // Minimum cost
    double maxCost() default 10000000.00; // Maximum cost (₹1 crore)
    double warningThreshold() default 50000.00; // Threshold for expensive trip warning
}