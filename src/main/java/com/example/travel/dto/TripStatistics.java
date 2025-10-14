package com.example.travel.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for trip statistics and dashboard data.
 * Contains aggregated information about trips for display purposes.
 */
public class TripStatistics {

    private Long totalTrips;
    private BigDecimal totalCost;
    private BigDecimal averageCost;
    private Map<String, BigDecimal> costByDestination;
    private Map<String, Long> tripCountByDestination;
    private Map<Integer, Long> tripsByMonth;
    private Map<Integer, BigDecimal> costByMonth;
    private String mostExpensiveDestination;
    private String mostVisitedDestination;
    private BigDecimal highestTripCost;
    private BigDecimal lowestTripCost;

    // Default constructor
    public TripStatistics() {
    }

    // Constructor with basic statistics
    public TripStatistics(Long totalTrips, BigDecimal totalCost, BigDecimal averageCost) {
        this.totalTrips = totalTrips;
        this.totalCost = totalCost;
        this.averageCost = averageCost;
    }

    // Getters and Setters
    public Long getTotalTrips() {
        return totalTrips != null ? totalTrips : 0L;
    }

    public void setTotalTrips(Long totalTrips) {
        this.totalTrips = totalTrips;
    }

    public BigDecimal getTotalCost() {
        return totalCost != null ? totalCost : BigDecimal.ZERO;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public BigDecimal getAverageCost() {
        return averageCost != null ? averageCost : BigDecimal.ZERO;
    }

    public void setAverageCost(BigDecimal averageCost) {
        this.averageCost = averageCost;
    }

    public Map<String, BigDecimal> getCostByDestination() {
        return costByDestination;
    }

    public void setCostByDestination(Map<String, BigDecimal> costByDestination) {
        this.costByDestination = costByDestination;
    }

    public Map<String, Long> getTripCountByDestination() {
        return tripCountByDestination;
    }

    public void setTripCountByDestination(Map<String, Long> tripCountByDestination) {
        this.tripCountByDestination = tripCountByDestination;
    }

    public Map<Integer, Long> getTripsByMonth() {
        return tripsByMonth;
    }

    public void setTripsByMonth(Map<Integer, Long> tripsByMonth) {
        this.tripsByMonth = tripsByMonth;
    }

    public Map<Integer, BigDecimal> getCostByMonth() {
        return costByMonth;
    }

    public void setCostByMonth(Map<Integer, BigDecimal> costByMonth) {
        this.costByMonth = costByMonth;
    }

    public String getMostExpensiveDestination() {
        return mostExpensiveDestination;
    }

    public void setMostExpensiveDestination(String mostExpensiveDestination) {
        this.mostExpensiveDestination = mostExpensiveDestination;
    }

    public String getMostVisitedDestination() {
        return mostVisitedDestination;
    }

    public void setMostVisitedDestination(String mostVisitedDestination) {
        this.mostVisitedDestination = mostVisitedDestination;
    }

    public BigDecimal getHighestTripCost() {
        return highestTripCost;
    }

    public void setHighestTripCost(BigDecimal highestTripCost) {
        this.highestTripCost = highestTripCost;
    }

    public BigDecimal getLowestTripCost() {
        return lowestTripCost;
    }

    public void setLowestTripCost(BigDecimal lowestTripCost) {
        this.lowestTripCost = lowestTripCost;
    }

    // Utility methods
    public boolean hasData() {
        return totalTrips != null && totalTrips > 0;
    }

    public String getFormattedTotalCost() {
        return totalCost != null ? String.format("$%.2f", totalCost) : "$0.00";
    }

    public String getFormattedAverageCost() {
        return averageCost != null ? String.format("$%.2f", averageCost) : "$0.00";
    }

    @Override
    public String toString() {
        return "TripStatistics{" +
                "totalTrips=" + totalTrips +
                ", totalCost=" + totalCost +
                ", averageCost=" + averageCost +
                ", mostExpensiveDestination='" + mostExpensiveDestination + '\'' +
                ", mostVisitedDestination='" + mostVisitedDestination + '\'' +
                '}';
    }
}