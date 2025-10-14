package com.example.travel.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom validation annotation for destination field.
 * Validates that destination contains meaningful content and follows naming conventions.
 */
@Documented
@Constraint(validatedBy = DestinationValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDestination {
    String message() default "Destination must be a valid location name";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}