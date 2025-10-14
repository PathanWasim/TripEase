package com.example.travel.validation;

import com.example.travel.model.Trip;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Validator for trip dates.
 * Ensures trip dates are reasonable and within acceptable ranges.
 */
public class TripDatesValidator implements ConstraintValidator<ValidTripDates, Trip> {

    private int maxDurationDays;
    private int maxFutureDays;
    private int maxPastDays;

    @Override
    public void initialize(ValidTripDates constraintAnnotation) {
        this.maxDurationDays = constraintAnnotation.maxDurationDays();
        this.maxFutureDays = constraintAnnotation.maxFutureDays();
        this.maxPastDays = constraintAnnotation.maxPastDays();
    }

    @Override
    public boolean isValid(Trip trip, ConstraintValidatorContext context) {
        if (trip == null || trip.getStartDate() == null || trip.getEndDate() == null) {
            return true; // Let other validators handle null values
        }

        LocalDate startDate = trip.getStartDate();
        LocalDate endDate = trip.getEndDate();
        LocalDate today = LocalDate.now();

        boolean isValid = true;
        context.disableDefaultConstraintViolation();

        // Check if start date is before end date
        if (!startDate.isBefore(endDate) && !startDate.equals(endDate)) {
            context.buildConstraintViolationWithTemplate("Start date must be before or equal to end date")
                    .addPropertyNode("startDate")
                    .addConstraintViolation();
            isValid = false;
        }

        // Check trip duration
        long durationDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (durationDays > maxDurationDays) {
            context.buildConstraintViolationWithTemplate(
                    String.format("Trip duration cannot exceed %d days (current: %d days)", maxDurationDays, durationDays))
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
            isValid = false;
        }

        // Check if start date is too far in the future
        long daysFromToday = ChronoUnit.DAYS.between(today, startDate);
        if (daysFromToday > maxFutureDays) {
            context.buildConstraintViolationWithTemplate(
                    String.format("Start date cannot be more than %d days in the future", maxFutureDays))
                    .addPropertyNode("startDate")
                    .addConstraintViolation();
            isValid = false;
        }

        // Check if end date is too far in the past
        long daysSinceEnd = ChronoUnit.DAYS.between(endDate, today);
        if (daysSinceEnd > maxPastDays) {
            context.buildConstraintViolationWithTemplate(
                    String.format("End date cannot be more than %d days in the past", maxPastDays))
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
            isValid = false;
        }

        // Warn about very short trips (less than 1 day)
        if (durationDays < 1) {
            context.buildConstraintViolationWithTemplate("Trip must be at least 1 day long")
                    .addPropertyNode("endDate")
                    .addConstraintViolation();
            isValid = false;
        }

        // Warn about weekend-only trips that might be typos
        if (startDate.equals(endDate) && (startDate.getDayOfWeek().getValue() == 6 || startDate.getDayOfWeek().getValue() == 7)) {
            // This is just a warning, not an error - we'll allow it but add a note
            // Could be enhanced to show warnings in the UI
        }

        return isValid;
    }
}