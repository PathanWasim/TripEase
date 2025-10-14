package com.example.travel.service;

import com.example.travel.exception.TripValidationException;
import com.example.travel.model.Trip;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Service for comprehensive trip validation.
 * Provides business logic validation beyond basic field validation.
 */
@Service
public class ValidationService {

    private static final Logger logger = LoggerFactory.getLogger(ValidationService.class);

    private final Validator validator;

    @Autowired
    public ValidationService(Validator validator) {
        this.validator = validator;
    }

    /**
     * Validate a trip with comprehensive business rules
     */
    public ValidationResult validateTrip(Trip trip) {
        logger.debug("Validating trip: {}", trip);

        ValidationResult result = new ValidationResult();

        // First, run standard Bean Validation
        Set<ConstraintViolation<Trip>> violations = validator.validate(trip);
        for (ConstraintViolation<Trip> violation : violations) {
            result.addError(violation.getPropertyPath().toString(), violation.getMessage());
        }

        // Additional business logic validation
        if (trip != null) {
            validateBusinessRules(trip, result);
        }

        logger.debug("Validation completed. Errors: {}, Warnings: {}", 
                    result.getErrors().size(), result.getWarnings().size());

        return result;
    }

    /**
     * Validate business rules beyond basic field validation
     */
    private void validateBusinessRules(Trip trip, ValidationResult result) {
        // Validate destination business rules
        validateDestinationBusinessRules(trip.getDestination(), result);

        // Validate date business rules
        if (trip.getStartDate() != null && trip.getEndDate() != null) {
            validateDateBusinessRules(trip.getStartDate(), trip.getEndDate(), result);
        }

        // Validate cost business rules
        if (trip.getCost() != null && trip.getStartDate() != null && trip.getEndDate() != null) {
            validateCostBusinessRules(trip.getCost(), trip.getStartDate(), trip.getEndDate(), result);
        }

        // Cross-field validation
        validateCrossFieldRules(trip, result);
    }

    /**
     * Validate destination business rules
     */
    private void validateDestinationBusinessRules(String destination, ValidationResult result) {
        if (destination == null || destination.trim().isEmpty()) {
            return; // Basic validation will handle this
        }

        String trimmed = destination.trim();

        // Check for common placeholder values
        String lowerDest = trimmed.toLowerCase();
        if (lowerDest.matches(".*(test|example|dummy|placeholder|tbd|tba).*")) {
            result.addWarning("destination", "Destination appears to be a placeholder. Please enter a real location.");
        }

        // Check for very generic destinations
        if (lowerDest.matches("^(city|country|place|location|somewhere)$")) {
            result.addError("destination", "Please enter a specific destination name.");
        }

        // Check for suspicious patterns
        if (trimmed.matches(".*[0-9]{3,}.*")) {
            result.addWarning("destination", "Destination contains many numbers. Please verify this is correct.");
        }
    }

    /**
     * Validate date business rules
     */
    private void validateDateBusinessRules(LocalDate startDate, LocalDate endDate, ValidationResult result) {
        LocalDate today = LocalDate.now();
        long durationDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        // Check for very long trips
        if (durationDays > 90) {
            result.addWarning("endDate", 
                String.format("This is a very long trip (%d days). Please verify the dates are correct.", durationDays));
        }

        // Check for trips starting in the past (but allow recent past)
        long daysFromToday = ChronoUnit.DAYS.between(today, startDate);
        if (daysFromToday < -7) {
            result.addWarning("startDate", "Trip start date is in the past. Is this a past trip you're recording?");
        }

        // Check for weekend-only trips that might be data entry errors
        if (durationDays == 1 && (startDate.getDayOfWeek().getValue() == 6 || startDate.getDayOfWeek().getValue() == 7)) {
            result.addInfo("dates", "This appears to be a weekend day trip.");
        }

        // Check for holidays/common travel dates
        if (isCommonHolidayPeriod(startDate, endDate)) {
            result.addInfo("dates", "This trip is during a popular holiday period. Consider booking early!");
        }
    }

    /**
     * Validate cost business rules
     */
    private void validateCostBusinessRules(BigDecimal cost, LocalDate startDate, LocalDate endDate, ValidationResult result) {
        long durationDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        BigDecimal costPerDay = cost.divide(BigDecimal.valueOf(durationDays), 2, BigDecimal.ROUND_HALF_UP);

        // Check for unusually low cost per day
        if (costPerDay.compareTo(BigDecimal.valueOf(10)) < 0) {
            result.addWarning("cost", 
                String.format("Cost per day is very low ($%.2f/day). Please verify the total cost is correct.", costPerDay));
        }

        // Check for unusually high cost per day
        if (costPerDay.compareTo(BigDecimal.valueOf(1000)) > 0) {
            result.addWarning("cost", 
                String.format("Cost per day is very high ($%.2f/day). Please verify the total cost is correct.", costPerDay));
        }

        // Check for round numbers that might be estimates
        if (cost.remainder(BigDecimal.valueOf(100)).equals(BigDecimal.ZERO) && cost.compareTo(BigDecimal.valueOf(500)) >= 0) {
            result.addInfo("cost", "Cost appears to be a round estimate. Consider updating with actual costs later.");
        }
    }

    /**
     * Cross-field validation rules
     */
    private void validateCrossFieldRules(Trip trip, ValidationResult result) {
        // Check if destination and dates make sense together
        if (trip.getDestination() != null && trip.getStartDate() != null) {
            String destination = trip.getDestination().toLowerCase();
            int month = trip.getStartDate().getMonthValue();

            // Seasonal warnings (simplified examples)
            if (destination.contains("ski") && (month >= 5 && month <= 9)) {
                result.addWarning("dates", "Ski destinations are typically better in winter months.");
            }

            if (destination.contains("beach") && (month >= 11 || month <= 2)) {
                result.addInfo("dates", "Beach destinations might be cooler during winter months.");
            }
        }
    }

    /**
     * Check if dates fall during common holiday periods
     */
    private boolean isCommonHolidayPeriod(LocalDate startDate, LocalDate endDate) {
        int startMonth = startDate.getMonthValue();
        int startDay = startDate.getDayOfMonth();
        int endMonth = endDate.getMonthValue();

        // Christmas/New Year period
        if ((startMonth == 12 && startDay >= 20) || (endMonth == 1)) {
            return true;
        }

        // Summer vacation period (July-August)
        if (startMonth >= 7 && startMonth <= 8) {
            return true;
        }

        // Spring break period (March-April)
        if (startMonth >= 3 && startMonth <= 4) {
            return true;
        }

        return false;
    }

    /**
     * Validation result container
     */
    public static class ValidationResult {
        private final List<ValidationMessage> errors = new ArrayList<>();
        private final List<ValidationMessage> warnings = new ArrayList<>();
        private final List<ValidationMessage> info = new ArrayList<>();

        public void addError(String field, String message) {
            errors.add(new ValidationMessage(field, message, MessageType.ERROR));
        }

        public void addWarning(String field, String message) {
            warnings.add(new ValidationMessage(field, message, MessageType.WARNING));
        }

        public void addInfo(String field, String message) {
            info.add(new ValidationMessage(field, message, MessageType.INFO));
        }

        public boolean hasErrors() {
            return !errors.isEmpty();
        }

        public boolean hasWarnings() {
            return !warnings.isEmpty();
        }

        public boolean hasInfo() {
            return !info.isEmpty();
        }

        public List<ValidationMessage> getErrors() {
            return errors;
        }

        public List<ValidationMessage> getWarnings() {
            return warnings;
        }

        public List<ValidationMessage> getInfo() {
            return info;
        }

        public List<String> getErrorMessages() {
            return errors.stream().map(ValidationMessage::getMessage).toList();
        }

        public void throwIfInvalid() throws TripValidationException {
            if (hasErrors()) {
                throw new TripValidationException("Trip validation failed", getErrorMessages());
            }
        }
    }

    /**
     * Validation message container
     */
    public static class ValidationMessage {
        private final String field;
        private final String message;
        private final MessageType type;

        public ValidationMessage(String field, String message, MessageType type) {
            this.field = field;
            this.message = message;
            this.type = type;
        }

        public String getField() { return field; }
        public String getMessage() { return message; }
        public MessageType getType() { return type; }
    }

    /**
     * Message type enumeration
     */
    public enum MessageType {
        ERROR, WARNING, INFO
    }
}