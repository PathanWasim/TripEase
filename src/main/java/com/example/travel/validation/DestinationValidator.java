package com.example.travel.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for destination field.
 * Ensures destination follows proper naming conventions and contains meaningful content.
 */
public class DestinationValidator implements ConstraintValidator<ValidDestination, String> {

    // Pattern to match valid destination names (letters, spaces, commas, hyphens, apostrophes)
    private static final Pattern DESTINATION_PATTERN = Pattern.compile("^[a-zA-Z\\s,.'\\-()]+$");
    
    // Common invalid patterns to reject
    private static final Pattern[] INVALID_PATTERNS = {
        Pattern.compile("^\\s*$"),                    // Only whitespace
        Pattern.compile("^[0-9]+$"),                  // Only numbers
        Pattern.compile("^[^a-zA-Z]*$"),              // No letters at all
        Pattern.compile(".*[<>\"&].*"),               // HTML/XML characters
        Pattern.compile(".*\\b(test|example|dummy|placeholder)\\b", Pattern.CASE_INSENSITIVE)
    };

    @Override
    public void initialize(ValidDestination constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String destination, ConstraintValidatorContext context) {
        if (destination == null || destination.trim().isEmpty()) {
            return true; // Let @NotBlank handle null/empty validation
        }

        String trimmedDestination = destination.trim();

        // Check minimum length (at least 2 characters)
        if (trimmedDestination.length() < 2) {
            addCustomMessage(context, "Destination must be at least 2 characters long");
            return false;
        }

        // Check if it matches the valid pattern
        if (!DESTINATION_PATTERN.matcher(trimmedDestination).matches()) {
            addCustomMessage(context, "Destination can only contain letters, spaces, commas, periods, hyphens, and apostrophes");
            return false;
        }

        // Check for invalid patterns
        for (Pattern invalidPattern : INVALID_PATTERNS) {
            if (invalidPattern.matcher(trimmedDestination).matches()) {
                addCustomMessage(context, "Please enter a valid destination name");
                return false;
            }
        }

        // Check for excessive repetition (e.g., "aaaa" or "----")
        if (hasExcessiveRepetition(trimmedDestination)) {
            addCustomMessage(context, "Destination appears to contain invalid repetitive characters");
            return false;
        }

        // Check for reasonable word count (1-10 words)
        String[] words = trimmedDestination.split("\\s+");
        if (words.length > 10) {
            addCustomMessage(context, "Destination name is too long (maximum 10 words)");
            return false;
        }

        return true;
    }

    /**
     * Check if the destination has excessive character repetition
     */
    private boolean hasExcessiveRepetition(String destination) {
        if (destination.length() < 4) {
            return false;
        }

        // Check for 4 or more consecutive identical characters
        for (int i = 0; i <= destination.length() - 4; i++) {
            char c = destination.charAt(i);
            if (c != ' ' && destination.charAt(i + 1) == c && 
                destination.charAt(i + 2) == c && destination.charAt(i + 3) == c) {
                return true;
            }
        }

        return false;
    }

    /**
     * Add custom validation message
     */
    private void addCustomMessage(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }
}