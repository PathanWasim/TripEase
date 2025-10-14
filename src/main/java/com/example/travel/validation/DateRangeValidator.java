package com.example.travel.validation;

import com.example.travel.model.Trip;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator implementation for ValidDateRange annotation
 * Ensures that the start date is before or equal to the end date
 */
public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Trip> {

    @Override
    public void initialize(ValidDateRange constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(Trip trip, ConstraintValidatorContext context) {
        if (trip == null) {
            return true; // Let other validators handle null objects
        }

        if (trip.getStartDate() == null || trip.getEndDate() == null) {
            return true; // Let @NotNull validators handle null dates
        }

        boolean isValid = !trip.getStartDate().isAfter(trip.getEndDate());

        if (!isValid) {
            // Disable default constraint violation
            context.disableDefaultConstraintViolation();
            
            // Add custom constraint violation with specific field targeting
            context.buildConstraintViolationWithTemplate("Start date must be before or equal to end date")
                    .addPropertyNode("startDate")
                    .addConstraintViolation();
        }

        return isValid;
    }
}