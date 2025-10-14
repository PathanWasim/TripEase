package com.example.travel.exception;

/**
 * Custom exception thrown when a trip is not found in the system.
 * This is a runtime exception that can be used in service layer operations.
 */
public class TripNotFoundException extends RuntimeException {

    private final Long tripId;

    /**
     * Constructor with message only
     * @param message the error message
     */
    public TripNotFoundException(String message) {
        super(message);
        this.tripId = null;
    }

    /**
     * Constructor with message and trip ID
     * @param message the error message
     * @param tripId the ID of the trip that was not found
     */
    public TripNotFoundException(String message, Long tripId) {
        super(message);
        this.tripId = tripId;
    }

    /**
     * Constructor with message and cause
     * @param message the error message
     * @param cause the underlying cause
     */
    public TripNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.tripId = null;
    }

    /**
     * Constructor with message, trip ID, and cause
     * @param message the error message
     * @param tripId the ID of the trip that was not found
     * @param cause the underlying cause
     */
    public TripNotFoundException(String message, Long tripId, Throwable cause) {
        super(message, cause);
        this.tripId = tripId;
    }

    /**
     * Get the trip ID that was not found
     * @return the trip ID, or null if not specified
     */
    public Long getTripId() {
        return tripId;
    }

    /**
     * Create a standard not found exception for a given trip ID
     * @param tripId the trip ID that was not found
     * @return TripNotFoundException with standard message
     */
    public static TripNotFoundException forId(Long tripId) {
        return new TripNotFoundException("Trip not found with ID: " + tripId, tripId);
    }
}