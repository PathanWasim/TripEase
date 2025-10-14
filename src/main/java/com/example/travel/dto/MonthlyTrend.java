package com.example.travel.dto;

import java.math.BigDecimal;

/**
 * DTO representing monthly travel spending trends.
 * Contains month/year data with spending amounts and trip counts.
 */
public class MonthlyTrend {
    
    private String month;
    private int year;
    private BigDecimal spending;
    private long tripCount;
    private String formattedSpending;
    private String monthYear; // Combined display format
    
    // Default constructor
    public MonthlyTrend() {
    }
    
    // Constructor with basic data
    public MonthlyTrend(String month, int year, BigDecimal spending, long tripCount) {
        this.month = month;
        this.year = year;
        this.spending = spending;
        this.tripCount = tripCount;
        this.monthYear = month + " " + year;
    }
    
    // Constructor with month number
    public MonthlyTrend(int monthNumber, int year, BigDecimal spending, long tripCount) {
        this.month = getMonthName(monthNumber);
        this.year = year;
        this.spending = spending;
        this.tripCount = tripCount;
        this.monthYear = this.month + " " + year;
    }
    
    // Getters and Setters
    public String getMonth() {
        return month;
    }
    
    public void setMonth(String month) {
        this.month = month;
    }
    
    public int getYear() {
        return year;
    }
    
    public void setYear(int year) {
        this.year = year;
    }
    
    public BigDecimal getSpending() {
        return spending;
    }
    
    public void setSpending(BigDecimal spending) {
        this.spending = spending;
    }
    
    public long getTripCount() {
        return tripCount;
    }
    
    public void setTripCount(long tripCount) {
        this.tripCount = tripCount;
    }
    
    public String getFormattedSpending() {
        return formattedSpending;
    }
    
    public void setFormattedSpending(String formattedSpending) {
        this.formattedSpending = formattedSpending;
    }
    
    public String getMonthYear() {
        return monthYear;
    }
    
    public void setMonthYear(String monthYear) {
        this.monthYear = monthYear;
    }
    
    /**
     * Get average spending per trip for this month
     * @return Average spending per trip
     */
    public BigDecimal getAverageSpendingPerTrip() {
        if (tripCount > 0 && spending != null) {
            return spending.divide(BigDecimal.valueOf(tripCount), 2, java.math.RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * Check if this is a high-spending month
     * @param averageMonthlySpending The overall average monthly spending
     * @return true if spending is above average
     */
    public boolean isHighSpendingMonth(BigDecimal averageMonthlySpending) {
        if (spending == null || averageMonthlySpending == null) {
            return false;
        }
        return spending.compareTo(averageMonthlySpending) > 0;
    }
    
    /**
     * Convert month number to month name
     * @param monthNumber Month number (1-12)
     * @return Month name
     */
    private String getMonthName(int monthNumber) {
        String[] months = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        };
        
        if (monthNumber >= 1 && monthNumber <= 12) {
            return months[monthNumber - 1];
        }
        return "Unknown";
    }
    
    @Override
    public String toString() {
        return "MonthlyTrend{" +
                "month='" + month + '\'' +
                ", year=" + year +
                ", spending=" + spending +
                ", tripCount=" + tripCount +
                '}';
    }
}