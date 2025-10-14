package com.example.travel.service;

import com.example.travel.dto.DestinationInsight;
import com.example.travel.dto.MonthlyTrend;
import com.example.travel.dto.TravelStatistics;
import com.example.travel.model.Trip;
import com.example.travel.repository.TripRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for calculating comprehensive travel statistics and analytics.
 * Provides real-time calculations for dashboard, landing page, and insights.
 */
@Service
@Transactional(readOnly = true)
public class TravelStatisticsService {
    
    private static final Logger logger = LoggerFactory.getLogger(TravelStatisticsService.class);
    
    private final TripRepository tripRepository;
    private final IndianCurrencyService currencyService;
    
    @Autowired
    public TravelStatisticsService(TripRepository tripRepository, IndianCurrencyService currencyService) {
        this.tripRepository = tripRepository;
        this.currencyService = currencyService;
    }
    
    /**
     * Calculate comprehensive travel statistics with fresh data
     * @return TravelStatistics object with all calculated metrics
     */
    @Transactional(readOnly = true)
    public TravelStatistics calculateStatistics() {
        logger.debug("Calculating comprehensive travel statistics");
        
        try {
            TravelStatistics stats = new TravelStatistics();
            
            // Basic counts and totals
            Long totalTripsCount = tripRepository.getTotalTripsCount();
            stats.setTotalTrips(totalTripsCount != null ? totalTripsCount : 0L);
            
            BigDecimal totalSpending = tripRepository.getTotalCost();
            stats.setTotalSpending(totalSpending != null ? totalSpending : BigDecimal.ZERO);
            
            // Calculate averages only if there are trips
            if (stats.getTotalTrips() > 0) {
                BigDecimal avgCostPerTrip = tripRepository.getAverageCost();
                stats.setAverageCostPerTrip(avgCostPerTrip != null ? avgCostPerTrip : BigDecimal.ZERO);
                
                // Get total days first
                Long totalDays = tripRepository.getTotalDaysTraveled();
                stats.setTotalDaysTraveled(totalDays != null ? totalDays : 0L);
                
                // Calculate average cost per day manually to avoid H2 DATEDIFF issues
                if (stats.getTotalDaysTraveled() > 0) {
                    BigDecimal avgCostPerDay = stats.getTotalSpending().divide(
                        BigDecimal.valueOf(stats.getTotalDaysTraveled()), 2, RoundingMode.HALF_UP);
                    stats.setAverageCostPerDay(avgCostPerDay);
                } else {
                    stats.setAverageCostPerDay(BigDecimal.ZERO);
                }
                
                Integer uniqueDestinations = tripRepository.getUniqueDestinationsCount();
                stats.setUniqueDestinations(uniqueDestinations != null ? uniqueDestinations : 0);
                
                // Get top destination
                Object[] topDestination = tripRepository.getMostVisitedDestination();
                if (topDestination != null && topDestination.length >= 2) {
                    stats.setTopDestination((String) topDestination[0]);
                    
                    // Get spending for top destination
                    List<Object[]> destinationSpending = tripRepository.getTopDestinationsBySpending();
                    for (Object[] row : destinationSpending) {
                        if (row[0].equals(stats.getTopDestination())) {
                            stats.setTopDestinationSpending((BigDecimal) row[1]);
                            break;
                        }
                    }
                }
                
                // Get recent trips for landing page
                Pageable recentTripsPageable = PageRequest.of(0, 6);
                List<Trip> recentTrips = tripRepository.findRecentTrips(recentTripsPageable);
                stats.setRecentTrips(recentTrips);
                
                // Get monthly spending trends
                Map<String, BigDecimal> monthlySpending = getMonthlySpendingMap();
                stats.setMonthlySpending(monthlySpending);
                
                // Get destination counts
                Map<String, Long> destinationCounts = getDestinationCountsMap();
                stats.setDestinationCounts(destinationCounts);
            }
            
            // Format currency values for display
            formatCurrencyValues(stats);
            
            logger.info("Successfully calculated statistics for {} trips", stats.getTotalTrips());
            return stats;
            
        } catch (Exception e) {
            logger.error("Error calculating travel statistics", e);
            // Return empty statistics in case of error
            TravelStatistics emptyStats = new TravelStatistics();
            formatCurrencyValues(emptyStats);
            return emptyStats;
        }
    }
    
    /**
     * Get monthly spending trends as a list of MonthlyTrend objects with fresh data
     * @return List of monthly trends
     */
    @Transactional(readOnly = true)
    public List<MonthlyTrend> getMonthlySpendingTrends() {
        logger.debug("Calculating monthly spending trends");
        
        List<Object[]> monthlyData = tripRepository.getMonthlySpending();
        List<MonthlyTrend> trends = new ArrayList<>();
        
        for (Object[] row : monthlyData) {
            Integer month = (Integer) row[0];
            Integer year = (Integer) row[1];
            BigDecimal spending = (BigDecimal) row[2];
            Long tripCount = (Long) row[3];
            
            MonthlyTrend trend = new MonthlyTrend(month, year, spending, tripCount);
            trend.setFormattedSpending(currencyService.formatCurrency(spending));
            trends.add(trend);
        }
        
        return trends;
    }
    
    /**
     * Get top destinations with detailed insights and fresh data
     * @return List of destination insights
     */
    @Transactional(readOnly = true)
    public List<DestinationInsight> getTopDestinations() {
        logger.debug("Calculating destination insights");
        
        List<Object[]> destinationData = tripRepository.getDestinationStatistics();
        List<DestinationInsight> insights = new ArrayList<>();
        
        // Calculate total spending for percentage calculations
        BigDecimal totalSpending = tripRepository.getTotalCost();
        if (totalSpending == null) totalSpending = BigDecimal.ZERO;
        
        for (Object[] row : destinationData) {
            String destination = (String) row[0];
            Long visitCount = (Long) row[1];
            BigDecimal spending = (BigDecimal) row[2];
            
            DestinationInsight insight = new DestinationInsight(destination, visitCount, spending);
            insight.setFormattedSpending(currencyService.formatCurrency(spending));
            insight.setFormattedAverageCost(currencyService.formatCurrency(insight.getAverageCostPerVisit()));
            
            // Calculate spending percentage
            if (totalSpending.compareTo(BigDecimal.ZERO) > 0) {
                double percentage = spending.divide(totalSpending, 4, RoundingMode.HALF_UP)
                                          .multiply(BigDecimal.valueOf(100))
                                          .doubleValue();
                insight.setSpendingPercentage(percentage);
            }
            
            insights.add(insight);
        }
        
        return insights;
    }
    
    /**
     * Get monthly spending as a map for template usage
     * @return Map of month-year to spending amount
     */
    private Map<String, BigDecimal> getMonthlySpendingMap() {
        List<Object[]> monthlyData = tripRepository.getMonthlySpending();
        Map<String, BigDecimal> monthlySpending = new LinkedHashMap<>();
        
        for (Object[] row : monthlyData) {
            Integer month = (Integer) row[0];
            Integer year = (Integer) row[1];
            BigDecimal spending = (BigDecimal) row[2];
            
            String monthYear = getMonthName(month) + " " + year;
            monthlySpending.put(monthYear, spending);
        }
        
        return monthlySpending;
    }
    
    /**
     * Get destination counts as a map
     * @return Map of destination to visit count
     */
    private Map<String, Long> getDestinationCountsMap() {
        List<Object[]> destinationData = tripRepository.getTripCountByDestination();
        Map<String, Long> destinationCounts = new LinkedHashMap<>();
        
        for (Object[] row : destinationData) {
            String destination = (String) row[0];
            Long count = (Long) row[1];
            destinationCounts.put(destination, count);
        }
        
        return destinationCounts;
    }
    
    /**
     * Format currency values in the statistics object
     * @param stats The statistics object to format
     */
    private void formatCurrencyValues(TravelStatistics stats) {
        stats.setFormattedTotalSpending(currencyService.formatLargeAmount(stats.getTotalSpending()));
        stats.setFormattedAverageCostPerTrip(currencyService.formatCurrency(stats.getAverageCostPerTrip()));
        stats.setFormattedAverageCostPerDay(currencyService.formatCurrency(stats.getAverageCostPerDay()));
        stats.setFormattedTopDestinationSpending(currencyService.formatCurrency(stats.getTopDestinationSpending()));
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
    
    /**
     * Check if there's enough data for meaningful analytics
     * @return true if there are at least 3 trips
     */
    public boolean hasEnoughDataForAnalytics() {
        Long totalTrips = tripRepository.getTotalTripsCount();
        return totalTrips != null && totalTrips >= 3;
    }
    
    /**
     * Get cost distribution statistics with fresh data
     * @return Map with budget, moderate, and premium trip counts
     */
    @Transactional(readOnly = true)
    public Map<String, Long> getCostDistribution() {
        Object[] distribution = tripRepository.getCostDistribution();
        Map<String, Long> result = new HashMap<>();
        
        if (distribution != null && distribution.length >= 3) {
            result.put("budget", ((Number) distribution[0]).longValue());      // < ₹10,000
            result.put("moderate", ((Number) distribution[1]).longValue());    // ₹10,000 - ₹50,000
            result.put("premium", ((Number) distribution[2]).longValue());     // > ₹50,000
        } else {
            result.put("budget", 0L);
            result.put("moderate", 0L);
            result.put("premium", 0L);
        }
        
        return result;
    }
}