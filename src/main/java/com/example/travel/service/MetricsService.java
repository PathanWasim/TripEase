package com.example.travel.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Service for tracking custom application metrics
 */
@Service
public class MetricsService {

    private final MeterRegistry meterRegistry;
    
    // Counters for business operations
    private final Counter tripCreatedCounter;
    private final Counter tripUpdatedCounter;
    private final Counter tripDeletedCounter;
    private final Counter searchPerformedCounter;
    private final Counter csvExportCounter;
    private final Counter validationErrorCounter;
    private final Counter securityViolationCounter;
    
    // Timers for performance tracking
    private final Timer databaseOperationTimer;
    private final Timer searchOperationTimer;
    private final Timer csvExportTimer;

    @Autowired
    public MetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialize counters
        this.tripCreatedCounter = Counter.builder("trips.created")
                .description("Number of trips created")
                .register(meterRegistry);
                
        this.tripUpdatedCounter = Counter.builder("trips.updated")
                .description("Number of trips updated")
                .register(meterRegistry);
                
        this.tripDeletedCounter = Counter.builder("trips.deleted")
                .description("Number of trips deleted")
                .register(meterRegistry);
                
        this.searchPerformedCounter = Counter.builder("searches.performed")
                .description("Number of search operations performed")
                .register(meterRegistry);
                
        this.csvExportCounter = Counter.builder("exports.csv")
                .description("Number of CSV exports performed")
                .register(meterRegistry);
                
        this.validationErrorCounter = Counter.builder("validation.errors")
                .description("Number of validation errors")
                .register(meterRegistry);
                
        this.securityViolationCounter = Counter.builder("security.violations")
                .description("Number of security violations detected")
                .register(meterRegistry);
        
        // Initialize timers
        this.databaseOperationTimer = Timer.builder("database.operations")
                .description("Time spent on database operations")
                .register(meterRegistry);
                
        this.searchOperationTimer = Timer.builder("search.operations")
                .description("Time spent on search operations")
                .register(meterRegistry);
                
        this.csvExportTimer = Timer.builder("export.csv.operations")
                .description("Time spent on CSV export operations")
                .register(meterRegistry);
    }

    // Counter methods
    public void incrementTripCreated() {
        tripCreatedCounter.increment();
    }

    public void incrementTripUpdated() {
        tripUpdatedCounter.increment();
    }

    public void incrementTripDeleted() {
        tripDeletedCounter.increment();
    }

    public void incrementSearchPerformed() {
        searchPerformedCounter.increment();
    }

    public void incrementCsvExport() {
        csvExportCounter.increment();
    }

    public void incrementValidationError() {
        validationErrorCounter.increment();
    }

    public void incrementSecurityViolation() {
        securityViolationCounter.increment();
    }

    // Timer methods
    public Timer.Sample startDatabaseTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordDatabaseOperation(Timer.Sample sample) {
        sample.stop(databaseOperationTimer);
    }

    public Timer.Sample startSearchTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordSearchOperation(Timer.Sample sample) {
        sample.stop(searchOperationTimer);
    }

    public Timer.Sample startCsvExportTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordCsvExportOperation(Timer.Sample sample) {
        sample.stop(csvExportTimer);
    }

    // Convenience methods for timing operations
    public void recordDatabaseOperation(long duration, TimeUnit timeUnit) {
        databaseOperationTimer.record(duration, timeUnit);
    }

    public void recordSearchOperation(long duration, TimeUnit timeUnit) {
        searchOperationTimer.record(duration, timeUnit);
    }

    public void recordCsvExportOperation(long duration, TimeUnit timeUnit) {
        csvExportTimer.record(duration, timeUnit);
    }

    // Gauge methods for current state metrics
    public void registerTripCountGauge(java.util.function.Supplier<Number> tripCountSupplier) {
        meterRegistry.gauge("trips.total.count", tripCountSupplier, supplier -> supplier.get().doubleValue());
    }

    public void registerActiveTripCountGauge(java.util.function.Supplier<Number> activeTripCountSupplier) {
        meterRegistry.gauge("trips.active.count", activeTripCountSupplier, supplier -> supplier.get().doubleValue());
    }

    public void registerTotalCostGauge(java.util.function.Supplier<Number> totalCostSupplier) {
        meterRegistry.gauge("trips.total.cost", totalCostSupplier, supplier -> supplier.get().doubleValue());
    }

    // Custom metrics for business insights
    public void recordTripDuration(long days) {
        meterRegistry.summary("trips.duration.days")
                .record(days);
    }

    public void recordTripCost(double cost) {
        meterRegistry.summary("trips.cost.amount")
                .record(cost);
    }

    public void recordDestinationPopularity(String destination) {
        meterRegistry.counter("destinations.visits", "destination", destination)
                .increment();
    }
}