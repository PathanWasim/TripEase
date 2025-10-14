package com.example.travel.service;

import com.example.travel.dto.TripSearchCriteria;
import com.example.travel.dto.TripStatistics;
import com.example.travel.exception.TripNotFoundException;
import com.example.travel.model.Trip;
import com.example.travel.repository.TripRepository;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for Trip entity providing business logic and transaction management.
 * Handles CRUD operations, search functionality, statistics calculation, and CSV export.
 */
@Service
@Transactional
public class TripService implements TripServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(TripService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final TripRepository tripRepository;
    private final InputSanitizationService sanitizationService;
    private final MetricsService metricsService;

    @Autowired
    public TripService(TripRepository tripRepository, InputSanitizationService sanitizationService, MetricsService metricsService) {
        this.tripRepository = tripRepository;
        this.sanitizationService = sanitizationService;
        this.metricsService = metricsService;
    }

    // CRUD Operations

    /**
     * Retrieve all trips
     * @return list of all trips
     */
    @Transactional(readOnly = true)
    public List<Trip> getAllTrips() {
        logger.debug("Retrieving all trips");
        return tripRepository.findAll();
    }

    /**
     * Retrieve all trips with pagination
     * @param pageable pagination information
     * @return page of trips
     */
    @Transactional(readOnly = true)
    public Page<Trip> getAllTrips(Pageable pageable) {
        logger.debug("Retrieving trips with pagination: {}", pageable);
        return tripRepository.findAll(pageable);
    }

    /**
     * Retrieve a trip by its ID
     * @param id the trip ID
     * @return the trip if found
     * @throws TripNotFoundException if trip is not found
     */
    @Transactional(readOnly = true)
    public Trip getTripById(Long id) {
        logger.debug("Retrieving trip with ID: {}", id);
        return tripRepository.findById(id)
                .orElseThrow(() -> new TripNotFoundException("Trip not found with ID: " + id));
    }

    /**
     * Save a new trip or update an existing one
     * @param trip the trip to save
     * @return the saved trip
     */
    public Trip saveTrip(Trip trip) {
        logger.debug("Saving trip: {}", trip);
        Timer.Sample sample = metricsService.startDatabaseTimer();
        
        try {
            // Sanitize input
            sanitizationService.sanitizeTripInput(trip);
            
            // Validate business rules
            validateTrip(trip);
            
            boolean isNewTrip = trip.getId() == null;
            Trip savedTrip = tripRepository.save(trip);
            
            // Track metrics
            if (isNewTrip) {
                metricsService.incrementTripCreated();
                metricsService.recordDestinationPopularity(savedTrip.getDestination());
                metricsService.recordTripDuration(savedTrip.getTripDurationDays());
                metricsService.recordTripCost(savedTrip.getCost().doubleValue());
            } else {
                metricsService.incrementTripUpdated();
            }
            
            logger.info("Trip saved successfully with ID: {}", savedTrip.getId());
            return savedTrip;
        } finally {
            metricsService.recordDatabaseOperation(sample);
        }
    }

    /**
     * Update an existing trip
     * @param id the trip ID to update
     * @param updatedTrip the updated trip data
     * @return the updated trip
     * @throws TripNotFoundException if trip is not found
     */
    public Trip updateTrip(Long id, Trip updatedTrip) {
        logger.debug("Updating trip with ID: {}", id);
        
        Trip existingTrip = getTripById(id);
        
        // Update fields
        existingTrip.setDestination(updatedTrip.getDestination());
        existingTrip.setStartDate(updatedTrip.getStartDate());
        existingTrip.setEndDate(updatedTrip.getEndDate());
        existingTrip.setCost(updatedTrip.getCost());
        
        // Validate business rules
        validateTrip(existingTrip);
        
        Trip savedTrip = tripRepository.save(existingTrip);
        logger.info("Trip updated successfully with ID: {}", savedTrip.getId());
        return savedTrip;
    }

    /**
     * Delete a trip by its ID
     * @param id the trip ID to delete
     * @throws TripNotFoundException if trip is not found
     */
    public void deleteTrip(Long id) {
        logger.debug("Deleting trip with ID: {}", id);
        Timer.Sample sample = metricsService.startDatabaseTimer();
        
        try {
            if (!tripRepository.existsById(id)) {
                throw new TripNotFoundException("Trip not found with ID: " + id);
            }
            
            tripRepository.deleteById(id);
            metricsService.incrementTripDeleted();
            logger.info("Trip deleted successfully with ID: {}", id);
        } finally {
            metricsService.recordDatabaseOperation(sample);
        }
    }

    // Search and Filter Operations

    /**
     * Search trips based on criteria
     * @param criteria the search criteria
     * @return list of trips matching the criteria
     */
    @Transactional(readOnly = true)
    public List<Trip> searchTrips(TripSearchCriteria criteria) {
        logger.debug("Searching trips with criteria: {}", criteria);
        Timer.Sample sample = metricsService.startSearchTimer();
        
        try {
            metricsService.incrementSearchPerformed();
            
            if (!criteria.hasAnyCriteria()) {
                return getAllTrips();
            }
            
            if (criteria.hasDestination() && criteria.hasDateRange()) {
                return tripRepository.findByDestinationContainingIgnoreCaseAndStartDateBetween(
                        criteria.getDestination(), criteria.getStartDate(), criteria.getEndDate());
            } else if (criteria.hasDestination()) {
                return tripRepository.findByDestinationContainingIgnoreCase(criteria.getDestination());
            } else if (criteria.hasDateRange()) {
                return tripRepository.findByStartDateBetween(criteria.getStartDate(), criteria.getEndDate());
            }
            
            return getAllTrips();
        } finally {
            metricsService.recordSearchOperation(sample);
        }
    }

    /**
     * Search trips with pagination
     * @param criteria the search criteria
     * @param pageable pagination information
     * @return page of trips matching the criteria
     */
    @Transactional(readOnly = true)
    public Page<Trip> searchTrips(TripSearchCriteria criteria, Pageable pageable) {
        logger.debug("Searching trips with criteria and pagination: {}, {}", criteria, pageable);
        
        if (!criteria.hasAnyCriteria()) {
            return getAllTrips(pageable);
        }
        
        if (criteria.hasDestination() && criteria.hasDateRange()) {
            return tripRepository.findByDestinationContainingIgnoreCaseAndStartDateBetween(
                    criteria.getDestination(), criteria.getStartDate(), criteria.getEndDate(), pageable);
        } else if (criteria.hasDestination()) {
            return tripRepository.findByDestinationContainingIgnoreCase(criteria.getDestination(), pageable);
        } else if (criteria.hasDateRange()) {
            return tripRepository.findByStartDateBetween(criteria.getStartDate(), criteria.getEndDate(), pageable);
        }
        
        return getAllTrips(pageable);
    }

    // Statistics and Dashboard Operations

    /**
     * Calculate comprehensive trip statistics
     * @return trip statistics object
     */
    @Transactional(readOnly = true)
    public TripStatistics getStatistics() {
        logger.debug("Calculating trip statistics");
        
        TripStatistics statistics = new TripStatistics();
        
        // Basic statistics
        statistics.setTotalTrips(tripRepository.getTotalTripsCount());
        statistics.setTotalCost(tripRepository.getTotalCost());
        statistics.setAverageCost(tripRepository.getAverageCost());
        
        // Cost by destination
        List<Object[]> costByDestination = tripRepository.getCostByDestination();
        Map<String, BigDecimal> costMap = costByDestination.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (BigDecimal) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
        statistics.setCostByDestination(costMap);
        
        // Trip count by destination
        List<Object[]> tripCountByDestination = tripRepository.getTripCountByDestination();
        Map<String, Long> countMap = tripCountByDestination.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
        statistics.setTripCountByDestination(countMap);
        
        // Monthly statistics for current year
        int currentYear = LocalDate.now().getYear();
        List<Object[]> tripsByMonth = tripRepository.getTripsByMonth(currentYear);
        Map<Integer, Long> monthlyTrips = tripsByMonth.stream()
                .collect(Collectors.toMap(
                        row -> (Integer) row[0],
                        row -> (Long) row[1]
                ));
        statistics.setTripsByMonth(monthlyTrips);
        
        List<Object[]> costByMonth = tripRepository.getCostByMonth(currentYear);
        Map<Integer, BigDecimal> monthlyCosts = costByMonth.stream()
                .collect(Collectors.toMap(
                        row -> (Integer) row[0],
                        row -> (BigDecimal) row[1]
                ));
        statistics.setCostByMonth(monthlyCosts);
        
        // Additional insights
        if (!costMap.isEmpty()) {
            statistics.setMostExpensiveDestination(costMap.keySet().iterator().next());
        }
        if (!countMap.isEmpty()) {
            statistics.setMostVisitedDestination(countMap.keySet().iterator().next());
        }
        
        Trip mostExpensive = tripRepository.findTopByOrderByCostDesc();
        if (mostExpensive != null) {
            statistics.setHighestTripCost(mostExpensive.getCost());
        }
        
        Trip leastExpensive = tripRepository.findTopByOrderByCostAsc();
        if (leastExpensive != null) {
            statistics.setLowestTripCost(leastExpensive.getCost());
        }
        
        logger.debug("Statistics calculated: {}", statistics);
        return statistics;
    }

    // Utility Operations

    /**
     * Get active trips (currently ongoing)
     * @return list of active trips
     */
    @Transactional(readOnly = true)
    public List<Trip> getActiveTrips() {
        return tripRepository.findActiveTrips(LocalDate.now());
    }

    /**
     * Get upcoming trips
     * @return list of upcoming trips
     */
    @Transactional(readOnly = true)
    public List<Trip> getUpcomingTrips() {
        return tripRepository.findUpcomingTrips(LocalDate.now());
    }

    /**
     * Get past trips
     * @return list of past trips
     */
    @Transactional(readOnly = true)
    public List<Trip> getPastTrips() {
        return tripRepository.findPastTrips(LocalDate.now());
    }

    // CSV Export Operations

    /**
     * Export all trips to CSV format
     * @return byte array containing CSV data
     */
    @Transactional(readOnly = true)
    public byte[] exportTripsToCSV() {
        logger.debug("Exporting trips to CSV");
        Timer.Sample sample = metricsService.startCsvExportTimer();
        
        try {
            List<Trip> trips = getAllTrips();
            metricsService.incrementCsvExport();
            return generateCSV(trips);
        } finally {
            metricsService.recordCsvExportOperation(sample);
        }
    }

    /**
     * Export filtered trips to CSV format
     * @param criteria search criteria for filtering
     * @return byte array containing CSV data
     */
    @Transactional(readOnly = true)
    public byte[] exportTripsToCSV(TripSearchCriteria criteria) {
        logger.debug("Exporting filtered trips to CSV with criteria: {}", criteria);
        
        List<Trip> trips = searchTrips(criteria);
        return generateCSV(trips);
    }

    // Private Helper Methods

    /**
     * Validate trip business rules
     * @param trip the trip to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateTrip(Trip trip) {
        if (trip == null) {
            throw new IllegalArgumentException("Trip cannot be null");
        }
        
        if (!trip.isDateRangeValid()) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
        
        if (trip.getCost() != null && trip.getCost().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cost must be a positive value");
        }
    }

    /**
     * Generate CSV content from trip list
     * @param trips list of trips to export
     * @return byte array containing CSV data
     */
    private byte[] generateCSV(List<Trip> trips) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(outputStream)) {
            
            // Write CSV header
            writer.println("ID,Destination,Start Date,End Date,Cost,Duration (Days),Created At");
            
            // Write trip data
            for (Trip trip : trips) {
                writer.printf("%d,%s,%s,%s,%.2f,%d,%s%n",
                        trip.getId(),
                        escapeCSVField(trip.getDestination()),
                        trip.getStartDate().format(DATE_FORMATTER),
                        trip.getEndDate().format(DATE_FORMATTER),
                        trip.getCost(),
                        trip.getTripDurationDays(),
                        trip.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                );
            }
            
            writer.flush();
            logger.info("CSV export completed for {} trips", trips.size());
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            logger.error("Error generating CSV export", e);
            throw new RuntimeException("Failed to generate CSV export", e);
        }
    }

    /**
     * Escape CSV field to handle commas and quotes
     * @param field the field to escape
     * @return escaped field
     */
    private String escapeCSVField(String field) {
        if (field == null) {
            return "";
        }
        
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        
        return field;
    }
}