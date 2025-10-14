package com.example.travel.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Data Transfer Object for trip search criteria.
 * Used to encapsulate search parameters for filtering trips.
 */
public class TripSearchCriteria {

    private String destination;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private String sortBy;
    private String sortDirection;

    // Default constructor
    public TripSearchCriteria() {
    }

    // Constructor with all fields
    public TripSearchCriteria(String destination, LocalDate startDate, LocalDate endDate) {
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Getters and Setters
    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }

    // Utility methods
    public boolean hasDestination() {
        return destination != null && !destination.trim().isEmpty();
    }

    public boolean hasDateRange() {
        return startDate != null && endDate != null;
    }

    public boolean hasStartDate() {
        return startDate != null;
    }

    public boolean hasEndDate() {
        return endDate != null;
    }

    public boolean hasAnyCriteria() {
        return hasDestination() || hasStartDate() || hasEndDate();
    }

    public boolean isDateRangeValid() {
        if (!hasDateRange()) {
            return true; // No date range specified, so it's valid
        }
        return !startDate.isAfter(endDate);
    }

    public void clear() {
        this.destination = null;
        this.startDate = null;
        this.endDate = null;
        this.sortBy = null;
        this.sortDirection = null;
    }

    @Override
    public String toString() {
        return "TripSearchCriteria{" +
                "destination='" + destination + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", sortBy='" + sortBy + '\'' +
                ", sortDirection='" + sortDirection + '\'' +
                '}';
    }
}