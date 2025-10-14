package com.example.travel.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom validation annotation for trip dates.
 * Validates that trip dates are reasonable (not too far in past/future, reasonable duration).
 */
@Documented
@Constraint(validatedBy = TripDatesValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTripDates {
    String message() default "Trip dates are not valid";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    
    // Configuration parameters
    int maxDurationDays() default 365;  // Maximum trip duration in days
    int maxFutureDays() default 1095;   // Maximum days in future (3 years)
    int maxPastDays() default 3650;     // Maximum days in past (10 years)
}