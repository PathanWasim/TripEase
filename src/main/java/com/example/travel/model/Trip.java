package com.example.travel.model;

import com.example.travel.validation.ValidDateRange;
import com.example.travel.validation.ValidDestination;
import com.example.travel.validation.ValidIndianCurrency;
import com.example.travel.validation.ValidTripCost;
import com.example.travel.validation.ValidTripDates;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Trip entity representing a travel record in the system.
 * Contains destination, dates, cost, and audit information.
 */
@Entity
@Table(name = "trips")
@ValidDateRange
@ValidTripDates
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Destination is required")
    @Size(min = 2, max = 100, message = "Destination must be between 2 and 100 characters")
    @ValidDestination
    @Column(nullable = false, length = 100)
    private String destination;

    @NotNull(message = "Start date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Cost is required")
    @ValidIndianCurrency(message = "Please enter a valid amount in Indian Rupees (₹)")
    @ValidTripCost
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cost;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Calculated fields (not persisted to database)
    @Transient
    private long durationDays;
    
    @Transient
    private BigDecimal costPerDay;
    
    @Transient
    private String formattedCost;
    
    @Transient
    private String formattedCostPerDay;
    
    @Transient
    private TripStatus status;

    // Default constructor
    public Trip() {
    }

    // Constructor with all fields except id and timestamps
    public Trip(String destination, LocalDate startDate, LocalDate endDate, BigDecimal cost) {
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.cost = cost;
    }

    // JPA lifecycle methods for audit timestamps
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Custom validation method to ensure start date is before end date
     * @return true if dates are valid, false otherwise
     */
    public boolean isDateRangeValid() {
        if (startDate == null || endDate == null) {
            return false;
        }
        return !startDate.isAfter(endDate);
    }

    /**
     * Calculate the duration of the trip in days
     * @return number of days between start and end date (inclusive)
     */
    public long getTripDurationDays() {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
    
    /**
     * Calculate the cost per day for this trip
     * @return cost per day as BigDecimal
     */
    public BigDecimal getCostPerDay() {
        if (cost == null || getTripDurationDays() == 0) {
            return BigDecimal.ZERO;
        }
        return cost.divide(BigDecimal.valueOf(getTripDurationDays()), 2, RoundingMode.HALF_UP);
    }
    
    /**
     * Get the current status of the trip based on dates
     * @return TripStatus enum value
     */
    public TripStatus getStatus() {
        if (startDate == null || endDate == null) {
            return TripStatus.UPCOMING;
        }
        
        LocalDate now = LocalDate.now();
        if (startDate.isAfter(now)) {
            return TripStatus.UPCOMING;
        } else if (endDate.isBefore(now)) {
            return TripStatus.COMPLETED;
        } else {
            return TripStatus.ACTIVE;
        }
    }
    
    /**
     * Check if the trip is currently active
     * @return true if trip is currently in progress
     */
    public boolean isActive() {
        return getStatus() == TripStatus.ACTIVE;
    }
    
    /**
     * Check if the trip is upcoming
     * @return true if trip hasn't started yet
     */
    public boolean isUpcoming() {
        return getStatus() == TripStatus.UPCOMING;
    }
    
    /**
     * Check if the trip is completed
     * @return true if trip has ended
     */
    public boolean isCompleted() {
        return getStatus() == TripStatus.COMPLETED;
    }
    
    /**
     * Get a human-readable description of the trip duration
     * @return duration description (e.g., "5 days", "1 day")
     */
    public String getDurationDescription() {
        long days = getTripDurationDays();
        if (days == 1) {
            return "1 day";
        } else {
            return days + " days";
        }
    }
    
    /**
     * Get the trip efficiency rating based on cost per day
     * @return efficiency rating (BUDGET, MODERATE, PREMIUM)
     */
    public String getEfficiencyRating() {
        BigDecimal costPerDay = getCostPerDay();
        if (costPerDay.compareTo(new BigDecimal("2000")) <= 0) {
            return "BUDGET";
        } else if (costPerDay.compareTo(new BigDecimal("5000")) <= 0) {
            return "MODERATE";
        } else {
            return "PREMIUM";
        }
    }
    
    /**
     * Check if this is a weekend trip (2 days or less)
     * @return true if trip duration is 2 days or less
     */
    public boolean isWeekendTrip() {
        return getTripDurationDays() <= 2;
    }
    
    /**
     * Check if this is a long trip (more than 7 days)
     * @return true if trip duration is more than 7 days
     */
    public boolean isLongTrip() {
        return getTripDurationDays() > 7;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Getters and setters for calculated fields
    public long getDurationDays() {
        return getTripDurationDays();
    }
    
    public void setDurationDays(long durationDays) {
        this.durationDays = durationDays;
    }
    
    public void setCostPerDay(BigDecimal costPerDay) {
        this.costPerDay = costPerDay;
    }
    
    public String getFormattedCost() {
        return formattedCost;
    }
    
    public void setFormattedCost(String formattedCost) {
        this.formattedCost = formattedCost;
    }
    
    public String getFormattedCostPerDay() {
        return formattedCostPerDay;
    }
    
    public void setFormattedCostPerDay(String formattedCostPerDay) {
        this.formattedCostPerDay = formattedCostPerDay;
    }
    
    public void setStatus(TripStatus status) {
        this.status = status;
    }

    // toString method for debugging
    @Override
    public String toString() {
        return "Trip{" +
                "id=" + id +
                ", destination='" + destination + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", cost=" + cost +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    // equals and hashCode methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Trip trip = (Trip) o;

        return id != null ? id.equals(trip.id) : trip.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}