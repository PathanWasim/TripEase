package com.example.travel.service;

import com.example.travel.dto.TripSearchCriteria;
import com.example.travel.dto.TripStatistics;
import com.example.travel.model.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interface defining the contract for Trip service operations.
 * Provides methods for CRUD operations, search, statistics, and export functionality.
 */
public interface TripServiceInterface {

    // CRUD Operations
    List<Trip> getAllTrips();
    Page<Trip> getAllTrips(Pageable pageable);
    Trip getTripById(Long id);
    Trip saveTrip(Trip trip);
    Trip updateTrip(Long id, Trip updatedTrip);
    void deleteTrip(Long id);

    // Search Operations
    List<Trip> searchTrips(TripSearchCriteria criteria);
    Page<Trip> searchTrips(TripSearchCriteria criteria, Pageable pageable);

    // Statistics Operations
    TripStatistics getStatistics();

    // Utility Operations
    List<Trip> getActiveTrips();
    List<Trip> getUpcomingTrips();
    List<Trip> getPastTrips();

    // Export Operations
    byte[] exportTripsToCSV();
    byte[] exportTripsToCSV(TripSearchCriteria criteria);
}