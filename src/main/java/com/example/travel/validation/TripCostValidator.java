package com.example.travel.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

/**
 * Validator for trip cost.
 * Ensures cost is reasonable and within acceptable ranges.
 */
public class TripCostValidator implements ConstraintValidator<ValidTripCost, BigDecimal> {

    private BigDecimal minCost;
    private BigDecimal maxCost;
    private BigDecimal warningThreshold;

    @Override
    public void initialize(ValidTripCost constraintAnnotation) {
        this.minCost = BigDecimal.valueOf(constraintAnnotation.minCost());
        this.maxCost = BigDecimal.valueOf(constraintAnnotation.maxCost());
        this.warningThreshold = BigDecimal.valueOf(constraintAnnotation.warningThreshold());
    }

    @Override
    public boolean isValid(BigDecimal cost, ConstraintValidatorContext context) {
        if (cost == null) {
            return true; // Let @NotNull handle null validation
        }

        boolean isValid = true;
        context.disableDefaultConstraintViolation();

        // Check minimum cost
        if (cost.compareTo(minCost) < 0) {
            context.buildConstraintViolationWithTemplate(
                    String.format("Cost must be at least $%.2f", minCost))
                    .addConstraintViolation();
            isValid = false;
        }

        // Check maximum cost
        if (cost.compareTo(maxCost) > 0) {
            context.buildConstraintViolationWithTemplate(
                    String.format("Cost cannot exceed $%.2f", maxCost))
                    .addConstraintViolation();
            isValid = false;
        }

        // Check for unrealistic precision (more than 2 decimal places)
        if (cost.scale() > 2) {
            context.buildConstraintViolationWithTemplate("Cost cannot have more than 2 decimal places")
                    .addConstraintViolation();
            isValid = false;
        }

        // Check for suspicious round numbers that might be placeholders
        if (isValid && isSuspiciousRoundNumber(cost)) {
            // This could be enhanced to show warnings in the UI
            // For now, we'll allow it but could add a warning message
        }

        return isValid;
    }

    /**
     * Check if the cost looks like a placeholder (e.g., 1000, 5000, 10000)
     */
    private boolean isSuspiciousRoundNumber(BigDecimal cost) {
        // Check if it's a round thousand with no cents
        if (cost.scale() == 0 || (cost.scale() <= 2 && cost.remainder(BigDecimal.valueOf(100)).equals(BigDecimal.ZERO))) {
            BigDecimal thousands = cost.divide(BigDecimal.valueOf(1000));
            return thousands.scale() == 0 && thousands.compareTo(BigDecimal.ONE) >= 0 && thousands.compareTo(BigDecimal.valueOf(50)) <= 0;
        }
        return false;
    }
}