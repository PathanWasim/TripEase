package com.example.travel.dto;

import java.math.BigDecimal;

/**
 * DTO representing insights about a specific destination.
 * Contains visit statistics, spending data, and formatted display values.
 */
public class DestinationInsight {
    
    private String destination;
    private long visitCount;
    private BigDecimal totalSpending;
    private BigDecimal averageCostPerVisit;
    private String formattedSpending;
    private String formattedAverageCost;
    private double spendingPercentage;
    
    // Default constructor
    public DestinationInsight() {
    }
    
    // Constructor with basic data
    public DestinationInsight(String destination, long visitCount, BigDecimal totalSpending) {
        this.destination = destination;
        this.visitCount = visitCount;
        this.totalSpending = totalSpending;
        
        // Calculate average cost per visit
        if (visitCount > 0 && totalSpending != null) {
            this.averageCostPerVisit = totalSpending.divide(
                BigDecimal.valueOf(visitCount), 2, java.math.RoundingMode.HALF_UP);
        } else {
            this.averageCostPerVisit = BigDecimal.ZERO;
        }
    }
    
    // Getters and Setters
    public String getDestination() {
        return destination;
    }
    
    public void setDestination(String destination) {
        this.destination = destination;
    }
    
    public long getVisitCount() {
        return visitCount;
    }
    
    public void setVisitCount(long visitCount) {
        this.visitCount = visitCount;
    }
    
    public BigDecimal getTotalSpending() {
        return totalSpending;
    }
    
    public void setTotalSpending(BigDecimal totalSpending) {
        this.totalSpending = totalSpending;
    }
    
    public BigDecimal getAverageCostPerVisit() {
        return averageCostPerVisit;
    }
    
    public void setAverageCostPerVisit(BigDecimal averageCostPerVisit) {
        this.averageCostPerVisit = averageCostPerVisit;
    }
    
    public String getFormattedSpending() {
        return formattedSpending;
    }
    
    public void setFormattedSpending(String formattedSpending) {
        this.formattedSpending = formattedSpending;
    }
    
    public String getFormattedAverageCost() {
        return formattedAverageCost;
    }
    
    public void setFormattedAverageCost(String formattedAverageCost) {
        this.formattedAverageCost = formattedAverageCost;
    }
    
    public double getSpendingPercentage() {
        return spendingPercentage;
    }
    
    public void setSpendingPercentage(double spendingPercentage) {
        this.spendingPercentage = spendingPercentage;
    }
    
    /**
     * Get visit frequency description
     * @return String describing visit frequency
     */
    public String getVisitFrequencyDescription() {
        if (visitCount == 1) {
            return "First visit";
        } else if (visitCount <= 3) {
            return "Occasional visits";
        } else if (visitCount <= 5) {
            return "Regular visits";
        } else {
            return "Frequent visits";
        }
    }
    
    /**
     * Check if this is a high-spending destination
     * @return true if spending percentage is above 20%
     */
    public boolean isHighSpendingDestination() {
        return spendingPercentage > 20.0;
    }
    
    @Override
    public String toString() {
        return "DestinationInsight{" +
                "destination='" + destination + '\'' +
                ", visitCount=" + visitCount +
                ", totalSpending=" + totalSpending +
                ", averageCostPerVisit=" + averageCostPerVisit +
                ", spendingPercentage=" + spendingPercentage +
                '}';
    }
}