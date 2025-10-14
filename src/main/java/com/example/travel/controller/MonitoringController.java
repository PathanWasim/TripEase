package com.example.travel.controller;

import com.example.travel.service.MetricsService;
import com.example.travel.service.TripService;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for monitoring and health check endpoints
 */
@Controller
@RequestMapping("/monitoring")
public class MonitoringController {

    private final HealthEndpoint healthEndpoint;
    private final InfoEndpoint infoEndpoint;
    private final MeterRegistry meterRegistry;
    private final TripService tripService;

    @Autowired
    public MonitoringController(HealthEndpoint healthEndpoint, 
                               InfoEndpoint infoEndpoint,
                               MeterRegistry meterRegistry,
                               TripService tripService) {
        this.healthEndpoint = healthEndpoint;
        this.infoEndpoint = infoEndpoint;
        this.meterRegistry = meterRegistry;
        this.tripService = tripService;
    }

    /**
     * Monitoring dashboard page
     */
    @GetMapping("/dashboard")
    public String monitoringDashboard(Model model) {
        // Health information
        model.addAttribute("health", healthEndpoint.health());
        
        // Application information
        model.addAttribute("info", infoEndpoint.info());
        
        // Custom metrics
        Map<String, Object> metrics = new HashMap<>();
        
        // Trip metrics
        metrics.put("tripsCreated", getCounterValue("trips.created"));
        metrics.put("tripsUpdated", getCounterValue("trips.updated"));
        metrics.put("tripsDeleted", getCounterValue("trips.deleted"));
        metrics.put("searchesPerformed", getCounterValue("searches.performed"));
        metrics.put("csvExports", getCounterValue("exports.csv"));
        metrics.put("validationErrors", getCounterValue("validation.errors"));
        metrics.put("securityViolations", getCounterValue("security.violations"));
        
        // Performance metrics
        metrics.put("avgDatabaseTime", getTimerMean("database.operations"));
        metrics.put("avgSearchTime", getTimerMean("search.operations"));
        metrics.put("avgExportTime", getTimerMean("export.csv.operations"));
        
        // HTTP metrics
        metrics.put("httpRequests", getCounterValue("http.server.requests"));
        metrics.put("avgResponseTime", getTimerMean("http.server.requests"));
        
        model.addAttribute("metrics", metrics);
        model.addAttribute("pageTitle", "System Monitoring");
        
        return "monitoring/dashboard";
    }

    /**
     * Health check endpoint (JSON)
     */
    @GetMapping("/health")
    @ResponseBody
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("health", healthEndpoint.health());
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    /**
     * Application metrics endpoint (JSON)
     */
    @GetMapping("/metrics")
    @ResponseBody
    public Map<String, Object> metrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        // Business metrics
        metrics.put("trips", Map.of(
            "created", getCounterValue("trips.created"),
            "updated", getCounterValue("trips.updated"),
            "deleted", getCounterValue("trips.deleted"),
            "total", tripService.getAllTrips().size()
        ));
        
        metrics.put("operations", Map.of(
            "searches", getCounterValue("searches.performed"),
            "exports", getCounterValue("exports.csv"),
            "validationErrors", getCounterValue("validation.errors"),
            "securityViolations", getCounterValue("security.violations")
        ));
        
        metrics.put("performance", Map.of(
            "avgDatabaseTime", getTimerMean("database.operations"),
            "avgSearchTime", getTimerMean("search.operations"),
            "avgExportTime", getTimerMean("export.csv.operations")
        ));
        
        return metrics;
    }

    /**
     * System status endpoint for load balancers
     */
    @GetMapping("/status")
    @ResponseBody
    public Map<String, String> status() {
        Map<String, String> status = new HashMap<>();
        try {
            // Check if we can access the database
            tripService.getAllTrips();
            status.put("status", "UP");
            status.put("database", "CONNECTED");
        } catch (Exception e) {
            status.put("status", "DOWN");
            status.put("database", "DISCONNECTED");
            status.put("error", e.getMessage());
        }
        status.put("timestamp", String.valueOf(System.currentTimeMillis()));
        return status;
    }

    // Helper methods
    private double getCounterValue(String meterName) {
        try {
            return meterRegistry.counter(meterName).count();
        } catch (Exception e) {
            return 0.0;
        }
    }

    private double getTimerMean(String meterName) {
        try {
            return meterRegistry.timer(meterName).mean(java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            return 0.0;
        }
    }
}