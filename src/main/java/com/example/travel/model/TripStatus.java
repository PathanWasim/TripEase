package com.example.travel.model;

/**
 * Enumeration representing the status of a trip based on current date.
 * Used to categorize trips as upcoming, active, or completed.
 */
public enum TripStatus {
    
    UPCOMING("Upcoming", "bg-primary", "text-primary"),
    ACTIVE("Active", "bg-success", "text-success"),
    COMPLETED("Completed", "bg-secondary", "text-muted");
    
    private final String displayName;
    private final String badgeClass;
    private final String textClass;
    
    TripStatus(String displayName, String badgeClass, String textClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.textClass = textClass;
    }
    
    /**
     * Get the display name for the status
     * @return Human-readable status name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get the CSS class for badge styling
     * @return Bootstrap badge CSS class
     */
    public String getBadgeClass() {
        return badgeClass;
    }
    
    /**
     * Get the CSS class for text styling
     * @return Bootstrap text CSS class
     */
    public String getTextClass() {
        return textClass;
    }
    
    /**
     * Get the CSS class for the status (alias for badgeClass)
     * @return CSS class for styling
     */
    public String getCssClass() {
        return badgeClass;
    }
    
    /**
     * Check if the trip is in progress
     * @return true if status is ACTIVE
     */
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    /**
     * Check if the trip is upcoming
     * @return true if status is UPCOMING
     */
    public boolean isUpcoming() {
        return this == UPCOMING;
    }
    
    /**
     * Check if the trip is completed
     * @return true if status is COMPLETED
     */
    public boolean isCompleted() {
        return this == COMPLETED;
    }
}