package com.example.travel.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Global exception handler for the Travel Management application.
 * Handles various types of exceptions and provides user-friendly error pages.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String ERROR_VIEW = "error";
    private static final String REDIRECT_HOME = "redirect:/";

    /**
     * Handle TripNotFoundException
     */
    @ExceptionHandler(TripNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleTripNotFound(TripNotFoundException ex, Model model, HttpServletRequest request) {
        logger.warn("Trip not found: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        model.addAttribute("status", HttpStatus.NOT_FOUND.value());
        model.addAttribute("error", "Trip Not Found");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle validation errors from @Valid annotations
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidationErrors(MethodArgumentNotValidException ex, Model model, HttpServletRequest request) {
        logger.warn("Validation error: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        StringBuilder errorMessage = new StringBuilder("Validation failed: ");
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errorMessage.append(error.getField()).append(" - ").append(error.getDefaultMessage()).append("; ")
        );
        
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Validation Error");
        model.addAttribute("message", errorMessage.toString());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle constraint violation exceptions
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleConstraintViolation(ConstraintViolationException ex, Model model, HttpServletRequest request) {
        logger.warn("Constraint violation: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        StringBuilder errorMessage = new StringBuilder("Data validation failed: ");
        ex.getConstraintViolations().forEach(violation -> 
            errorMessage.append(violation.getPropertyPath()).append(" - ").append(violation.getMessage()).append("; ")
        );
        
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Data Validation Error");
        model.addAttribute("message", errorMessage.toString());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle data integrity violations (database constraints)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDataIntegrityViolation(DataIntegrityViolationException ex, Model model, HttpServletRequest request) {
        logger.error("Data integrity violation: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        String userMessage = "A database constraint was violated. This might be due to duplicate data or invalid references.";
        
        model.addAttribute("status", HttpStatus.CONFLICT.value());
        model.addAttribute("error", "Data Integrity Error");
        model.addAttribute("message", userMessage);
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle method argument type mismatch (e.g., invalid path variables)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException ex, Model model, HttpServletRequest request) {
        logger.warn("Type mismatch error: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s", 
                                     ex.getValue(), ex.getName(), ex.getRequiredType().getSimpleName());
        
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Invalid Parameter");
        model.addAttribute("message", message);
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle date parsing exceptions
     */
    @ExceptionHandler(DateTimeParseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleDateTimeParseException(DateTimeParseException ex, Model model, HttpServletRequest request) {
        logger.warn("Date parsing error: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Invalid Date Format");
        model.addAttribute("message", "Please enter dates in the correct format (YYYY-MM-DD).");
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle trip validation exceptions
     */
    @ExceptionHandler(TripValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleTripValidation(TripValidationException ex, Model model, HttpServletRequest request) {
        logger.warn("Trip validation error: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Trip Validation Error");
        model.addAttribute("message", ex.getFormattedErrors());
        model.addAttribute("validationErrors", ex.getValidationErrors());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle export exceptions
     */
    @ExceptionHandler(ExportException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleExportException(ExportException ex, Model model, HttpServletRequest request) {
        logger.error("Export error: {} - Request: {}", ex.getDetailedMessage(), request.getRequestURI());
        
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("error", "Export Error");
        model.addAttribute("message", ex.getDetailedMessage());
        model.addAttribute("exportFormat", ex.getExportFormat());
        model.addAttribute("recordCount", ex.getRecordCount());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle illegal argument exceptions
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(IllegalArgumentException ex, Model model, HttpServletRequest request) {
        logger.warn("Illegal argument: {} - Request: {}", ex.getMessage(), request.getRequestURI());
        
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Invalid Input");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle runtime exceptions
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleRuntimeException(RuntimeException ex, Model model, HttpServletRequest request) {
        logger.error("Runtime exception: {} - Request: {}", ex.getMessage(), request.getRequestURI(), ex);
        
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("error", "Internal Server Error");
        model.addAttribute("message", "An unexpected error occurred. Please try again later.");
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGenericException(Exception ex, Model model, HttpServletRequest request) {
        logger.error("Unexpected exception: {} - Request: {}", ex.getMessage(), request.getRequestURI(), ex);
        
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("error", "Internal Server Error");
        model.addAttribute("message", "An unexpected error occurred. Please contact support if the problem persists.");
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("path", request.getRequestURI());
        
        return ERROR_VIEW;
    }

    /**
     * Handle exceptions that should redirect with flash attributes
     */
    @ExceptionHandler({TripNotFoundException.class})
    public String handleRedirectExceptions(Exception ex, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        // Only redirect for specific requests (like form submissions)
        if ("POST".equalsIgnoreCase(request.getMethod()) || request.getRequestURI().contains("/edit/") || request.getRequestURI().contains("/delete/")) {
            logger.warn("Redirecting due to exception: {} - Request: {}", ex.getMessage(), request.getRequestURI());
            
            if (ex instanceof TripNotFoundException) {
                redirectAttributes.addFlashAttribute("errorMessage", "Trip not found.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "An error occurred: " + ex.getMessage());
            }
            
            return REDIRECT_HOME;
        }
        
        // For other requests, let the specific handler deal with it
        throw new RuntimeException(ex);
    }
}