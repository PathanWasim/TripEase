package com.example.travel.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DTO containing comprehensive travel statistics and analytics data.
 * Used to transfer calculated statistics from service layer to controllers and templates.
 */
public class TravelStatistics {
    
    private long totalTrips;
    private BigDecimal totalSpending;
    private BigDecimal averageCostPerTrip;
    private BigDecimal averageCostPerDay;
    private long totalDaysTraveled;
    private int uniqueDestinations;
    private String topDestination;
    private BigDecimal topDestinationSpending;
    private Map<String, BigDecimal> monthlySpending;
    private Map<String, Long> destinationCounts;
    private List<com.example.travel.model.Trip> recentTrips;
    
    // Formatted currency strings for display
    private String formattedTotalSpending;
    private String formattedAverageCostPerTrip;
    private String formattedAverageCostPerDay;
    private String formattedTopDestinationSpending;
    
    // Default constructor
    public TravelStatistics() {
    }
    
    // Constructor with basic statistics
    public TravelStatistics(long totalTrips, BigDecimal totalSpending, 
                           BigDecimal averageCostPerTrip, BigDecimal averageCostPerDay,
                           long totalDaysTraveled, int uniqueDestinations) {
        this.totalTrips = totalTrips;
        this.totalSpending = totalSpending;
        this.averageCostPerTrip = averageCostPerTrip;
        this.averageCostPerDay = averageCostPerDay;
        this.totalDaysTraveled = totalDaysTraveled;
        this.uniqueDestinations = uniqueDestinations;
    }
    
    // Getters and Setters
    public long getTotalTrips() {
        return totalTrips;
    }
    
    public void setTotalTrips(long totalTrips) {
        this.totalTrips = totalTrips;
    }
    
    public BigDecimal getTotalSpending() {
        return totalSpending;
    }
    
    public void setTotalSpending(BigDecimal totalSpending) {
        this.totalSpending = totalSpending;
    }
    
    public BigDecimal getAverageCostPerTrip() {
        return averageCostPerTrip;
    }
    
    public void setAverageCostPerTrip(BigDecimal averageCostPerTrip) {
        this.averageCostPerTrip = averageCostPerTrip;
    }
    
    public BigDecimal getAverageCostPerDay() {
        return averageCostPerDay;
    }
    
    public void setAverageCostPerDay(BigDecimal averageCostPerDay) {
        this.averageCostPerDay = averageCostPerDay;
    }
    
    public long getTotalDaysTraveled() {
        return totalDaysTraveled;
    }
    
    public void setTotalDaysTraveled(long totalDaysTraveled) {
        this.totalDaysTraveled = totalDaysTraveled;
    }
    
    public int getUniqueDestinations() {
        return uniqueDestinations;
    }
    
    public void setUniqueDestinations(int uniqueDestinations) {
        this.uniqueDestinations = uniqueDestinations;
    }
    
    public String getTopDestination() {
        return topDestination;
    }
    
    public void setTopDestination(String topDestination) {
        this.topDestination = topDestination;
    }
    
    public BigDecimal getTopDestinationSpending() {
        return topDestinationSpending;
    }
    
    public void setTopDestinationSpending(BigDecimal topDestinationSpending) {
        this.topDestinationSpending = topDestinationSpending;
    }
    
    public Map<String, BigDecimal> getMonthlySpending() {
        return monthlySpending;
    }
    
    public void setMonthlySpending(Map<String, BigDecimal> monthlySpending) {
        this.monthlySpending = monthlySpending;
    }
    
    public Map<String, Long> getDestinationCounts() {
        return destinationCounts;
    }
    
    public void setDestinationCounts(Map<String, Long> destinationCounts) {
        this.destinationCounts = destinationCounts;
    }
    
    public List<com.example.travel.model.Trip> getRecentTrips() {
        return recentTrips;
    }
    
    public void setRecentTrips(List<com.example.travel.model.Trip> recentTrips) {
        this.recentTrips = recentTrips;
    }
    
    // Formatted currency getters and setters
    public String getFormattedTotalSpending() {
        return formattedTotalSpending;
    }
    
    public void setFormattedTotalSpending(String formattedTotalSpending) {
        this.formattedTotalSpending = formattedTotalSpending;
    }
    
    public String getFormattedAverageCostPerTrip() {
        return formattedAverageCostPerTrip;
    }
    
    public void setFormattedAverageCostPerTrip(String formattedAverageCostPerTrip) {
        this.formattedAverageCostPerTrip = formattedAverageCostPerTrip;
    }
    
    public String getFormattedAverageCostPerDay() {
        return formattedAverageCostPerDay;
    }
    
    public void setFormattedAverageCostPerDay(String formattedAverageCostPerDay) {
        this.formattedAverageCostPerDay = formattedAverageCostPerDay;
    }
    
    public String getFormattedTopDestinationSpending() {
        return formattedTopDestinationSpending;
    }
    
    public void setFormattedTopDestinationSpending(String formattedTopDestinationSpending) {
        this.formattedTopDestinationSpending = formattedTopDestinationSpending;
    }
    
    /**
     * Check if there are any trips in the statistics
     * @return true if there are trips, false otherwise
     */
    public boolean hasTrips() {
        return totalTrips > 0;
    }
    
    /**
     * Check if there are enough trips for meaningful analytics
     * @return true if there are at least 3 trips
     */
    public boolean hasEnoughDataForAnalytics() {
        return totalTrips >= 3;
    }
    
    @Override
    public String toString() {
        return "TravelStatistics{" +
                "totalTrips=" + totalTrips +
                ", totalSpending=" + totalSpending +
                ", averageCostPerTrip=" + averageCostPerTrip +
                ", averageCostPerDay=" + averageCostPerDay +
                ", totalDaysTraveled=" + totalDaysTraveled +
                ", uniqueDestinations=" + uniqueDestinations +
                ", topDestination='" + topDestination + '\'' +
                '}';
    }
}