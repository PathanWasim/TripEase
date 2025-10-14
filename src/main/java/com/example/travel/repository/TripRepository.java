package com.example.travel.repository;

import com.example.travel.model.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Trip entity providing data access operations.
 * Extends JpaRepository to inherit basic CRUD operations and adds custom query methods.
 */
@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    // Search methods for filtering functionality

    /**
     * Find trips by destination containing the given text (case-insensitive)
     * @param destination the destination text to search for
     * @return list of trips matching the destination criteria
     */
    List<Trip> findByDestinationContainingIgnoreCase(String destination);

    /**
     * Find trips by destination containing the given text with pagination
     * @param destination the destination text to search for
     * @param pageable pagination information
     * @return page of trips matching the destination criteria
     */
    Page<Trip> findByDestinationContainingIgnoreCase(String destination, Pageable pageable);

    /**
     * Find trips within a specific date range (start date between given dates)
     * @param startDate the earliest start date
     * @param endDate the latest start date
     * @return list of trips within the date range
     */
    List<Trip> findByStartDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Find trips within a specific date range with pagination
     * @param startDate the earliest start date
     * @param endDate the latest start date
     * @param pageable pagination information
     * @return page of trips within the date range
     */
    Page<Trip> findByStartDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * Find trips by destination and date range (combined search)
     * @param destination the destination text to search for
     * @param startDate the earliest start date
     * @param endDate the latest start date
     * @return list of trips matching both criteria
     */
    List<Trip> findByDestinationContainingIgnoreCaseAndStartDateBetween(
            String destination, LocalDate startDate, LocalDate endDate);

    /**
     * Find trips by destination and date range with pagination
     * @param destination the destination text to search for
     * @param startDate the earliest start date
     * @param endDate the latest start date
     * @param pageable pagination information
     * @return page of trips matching both criteria
     */
    Page<Trip> findByDestinationContainingIgnoreCaseAndStartDateBetween(
            String destination, LocalDate startDate, LocalDate endDate, Pageable pageable);

    // Statistics and aggregation queries

    /**
     * Calculate the total cost of all trips
     * @return the sum of all trip costs, or null if no trips exist
     */
    @Query("SELECT SUM(t.cost) FROM Trip t")
    BigDecimal getTotalCost();

    /**
     * Count the total number of trips
     * @return the total number of trips
     */
    @Query("SELECT COUNT(t) FROM Trip t")
    Long getTotalTripsCount();

    /**
     * Calculate the average cost per trip
     * @return the average cost per trip, or null if no trips exist
     */
    @Query("SELECT AVG(t.cost) FROM Trip t")
    BigDecimal getAverageCost();

    /**
     * Get cost summary by destination (destination and total cost)
     * @return list of object arrays containing [destination, total_cost]
     */
    @Query("SELECT t.destination, SUM(t.cost) FROM Trip t GROUP BY t.destination ORDER BY SUM(t.cost) DESC")
    List<Object[]> getCostByDestination();

    /**
     * Get trip count by destination
     * @return list of object arrays containing [destination, trip_count]
     */
    @Query("SELECT t.destination, COUNT(t) FROM Trip t GROUP BY t.destination ORDER BY COUNT(t) DESC")
    List<Object[]> getTripCountByDestination();

    /**
     * Get trips by month for the current year (for dashboard charts)
     * @param year the year to filter by
     * @return list of object arrays containing [month, trip_count]
     */
    @Query("SELECT MONTH(t.startDate), COUNT(t) FROM Trip t WHERE YEAR(t.startDate) = :year GROUP BY MONTH(t.startDate) ORDER BY MONTH(t.startDate)")
    List<Object[]> getTripsByMonth(@Param("year") int year);

    /**
     * Get cost by month for the current year
     * @param year the year to filter by
     * @return list of object arrays containing [month, total_cost]
     */
    @Query("SELECT MONTH(t.startDate), SUM(t.cost) FROM Trip t WHERE YEAR(t.startDate) = :year GROUP BY MONTH(t.startDate) ORDER BY MONTH(t.startDate)")
    List<Object[]> getCostByMonth(@Param("year") int year);

    // Additional utility queries

    /**
     * Find the most expensive trip
     * @return the trip with the highest cost
     */
    Trip findTopByOrderByCostDesc();

    /**
     * Find the least expensive trip
     * @return the trip with the lowest cost
     */
    Trip findTopByOrderByCostAsc();

    /**
     * Find recent trips (ordered by creation date)
     * @param pageable pagination information
     * @return page of recent trips
     */
    Page<Trip> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find trips by destination (exact match, case-insensitive)
     * @param destination the exact destination name
     * @return list of trips to the specified destination
     */
    List<Trip> findByDestinationIgnoreCase(String destination);

    /**
     * Check if any trips exist for a specific destination
     * @param destination the destination to check
     * @return true if trips exist for the destination, false otherwise
     */
    boolean existsByDestinationIgnoreCase(String destination);

    /**
     * Find trips that are currently active (today is between start and end date)
     * @param currentDate the current date
     * @return list of currently active trips
     */
    @Query("SELECT t FROM Trip t WHERE :currentDate BETWEEN t.startDate AND t.endDate")
    List<Trip> findActiveTrips(@Param("currentDate") LocalDate currentDate);

    /**
     * Find upcoming trips (start date is in the future)
     * @param currentDate the current date
     * @return list of upcoming trips
     */
    @Query("SELECT t FROM Trip t WHERE t.startDate > :currentDate ORDER BY t.startDate ASC")
    List<Trip> findUpcomingTrips(@Param("currentDate") LocalDate currentDate);

    /**
     * Find past trips (end date is in the past)
     * @param currentDate the current date
     * @return list of past trips
     */
    @Query("SELECT t FROM Trip t WHERE t.endDate < :currentDate ORDER BY t.endDate DESC")
    List<Trip> findPastTrips(@Param("currentDate") LocalDate currentDate);

    // Enhanced analytics queries for dynamic statistics

    /**
     * Calculate total days traveled across all trips
     * @return total number of days traveled
     */
    @Query(value = "SELECT SUM(DATEDIFF('DAY', start_date, end_date) + 1) FROM trips", nativeQuery = true)
    Long getTotalDaysTraveled();

    /**
     * Count unique destinations visited
     * @return number of unique destinations
     */
    @Query("SELECT COUNT(DISTINCT t.destination) FROM Trip t")
    Integer getUniqueDestinationsCount();

    /**
     * Get destination statistics (destination, visit count, total spending)
     * @return list of object arrays containing [destination, visit_count, total_spending]
     */
    @Query("SELECT t.destination, COUNT(t), SUM(t.cost) FROM Trip t GROUP BY t.destination ORDER BY COUNT(t) DESC")
    List<Object[]> getDestinationStatistics();

    /**
     * Get monthly spending trends (month, year, total spending, trip count)
     * @return list of object arrays containing [month, year, total_spending, trip_count]
     */
    @Query("SELECT MONTH(t.startDate), YEAR(t.startDate), SUM(t.cost), COUNT(t) FROM Trip t GROUP BY YEAR(t.startDate), MONTH(t.startDate) ORDER BY YEAR(t.startDate), MONTH(t.startDate)")
    List<Object[]> getMonthlySpending();

    /**
     * Find recent trips for landing page display
     * @param pageable pagination information
     * @return list of recent trips ordered by creation date
     */
    @Query("SELECT t FROM Trip t ORDER BY t.createdAt DESC")
    List<Trip> findRecentTrips(Pageable pageable);

    /**
     * Get top destinations by total spending
     * @return list of object arrays containing [destination, total_spending, visit_count]
     */
    @Query("SELECT t.destination, SUM(t.cost), COUNT(t) FROM Trip t GROUP BY t.destination ORDER BY SUM(t.cost) DESC")
    List<Object[]> getTopDestinationsBySpending();

    /**
     * Get average cost per day across all trips
     * @return average cost per day
     */
    @Query(value = "SELECT AVG(cost / (DATEDIFF('DAY', start_date, end_date) + 1)) FROM trips", nativeQuery = true)
    BigDecimal getAverageCostPerDay();

    /**
     * Find the most visited destination
     * @return object array containing [destination, visit_count]
     */
    @Query("SELECT t.destination, COUNT(t) FROM Trip t GROUP BY t.destination ORDER BY COUNT(t) DESC LIMIT 1")
    Object[] getMostVisitedDestination();

    /**
     * Get spending by year
     * @return list of object arrays containing [year, total_spending, trip_count]
     */
    @Query("SELECT YEAR(t.startDate), SUM(t.cost), COUNT(t) FROM Trip t GROUP BY YEAR(t.startDate) ORDER BY YEAR(t.startDate)")
    List<Object[]> getYearlySpending();

    /**
     * Get trips within a specific cost range
     * @param minCost minimum cost
     * @param maxCost maximum cost
     * @return list of trips within the cost range
     */
    @Query("SELECT t FROM Trip t WHERE t.cost BETWEEN :minCost AND :maxCost ORDER BY t.cost")
    List<Trip> findTripsByCostRange(@Param("minCost") BigDecimal minCost, @Param("maxCost") BigDecimal maxCost);

    /**
     * Get cost distribution statistics
     * @return list of object arrays containing cost range statistics
     */
    @Query("SELECT " +
           "SUM(CASE WHEN t.cost < 10000 THEN 1 ELSE 0 END) as budget, " +
           "SUM(CASE WHEN t.cost BETWEEN 10000 AND 50000 THEN 1 ELSE 0 END) as moderate, " +
           "SUM(CASE WHEN t.cost > 50000 THEN 1 ELSE 0 END) as premium " +
           "FROM Trip t")
    Object[] getCostDistribution();
}