package com.example.travel.controller;

import com.example.travel.dto.DestinationInsight;
import com.example.travel.dto.MonthlyTrend;
import com.example.travel.dto.TripSearchCriteria;
import com.example.travel.dto.TripStatistics;
import com.example.travel.dto.TravelStatistics;
import com.example.travel.exception.TripNotFoundException;
import com.example.travel.model.Trip;
import com.example.travel.service.ExportService;
import com.example.travel.service.IndianCurrencyService;
import com.example.travel.service.TravelStatisticsService;
import com.example.travel.service.TripServiceInterface;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageImpl;

/**
 * Controller for handling Trip-related web requests.
 * Manages CRUD operations, search functionality, and dashboard views.
 */
@Controller
public class TripController {

    private static final Logger logger = LoggerFactory.getLogger(TripController.class);
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final String REDIRECT_HOME = "redirect:/";

    private final TripServiceInterface tripService;
    private final ExportService exportService;
    private final TravelStatisticsService statisticsService;
    private final IndianCurrencyService currencyService;

    @Autowired
    public TripController(TripServiceInterface tripService, ExportService exportService,
                         TravelStatisticsService statisticsService, IndianCurrencyService currencyService) {
        this.tripService = tripService;
        this.exportService = exportService;
        this.statisticsService = statisticsService;
        this.currencyService = currencyService;
    }

    /**
     * Display the professional landing page with dynamic statistics
     */
    @GetMapping("/")
    public String home(Model model) {
        logger.debug("Displaying professional landing page with dynamic statistics");
        
        try {
            // Get comprehensive travel statistics
            TravelStatistics stats = statisticsService.calculateStatistics();
            
            // Add statistics to model
            model.addAttribute("statistics", stats);
            model.addAttribute("hasTrips", stats.hasTrips());
            model.addAttribute("hasEnoughData", stats.hasEnoughDataForAnalytics());
            
            // Add recent trips for display
            if (stats.getRecentTrips() != null && !stats.getRecentTrips().isEmpty()) {
                // Format currency for each trip
                for (Trip trip : stats.getRecentTrips()) {
                    trip.setFormattedCost(currencyService.formatCurrency(trip.getCost()));
                    trip.setFormattedCostPerDay(currencyService.formatCurrency(trip.getCostPerDay()));
                }
                model.addAttribute("recentTrips", stats.getRecentTrips());
            }
            
            // Add page metadata
            model.addAttribute("pageTitle", "TripEase - Your Travel Companion");
            model.addAttribute("showHero", true);
            
            logger.info("Landing page loaded with {} trips and {} destinations", 
                       stats.getTotalTrips(), stats.getUniqueDestinations());
            
            return "index";
            
        } catch (Exception e) {
            logger.error("Error loading landing page", e);
            model.addAttribute("errorMessage", "Unable to load travel statistics. Please try again.");
            return "index";
        }
    }
    
    /**
     * Display all trips with pagination and sorting
     */
    @GetMapping("/trips")
    public String listTrips(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Model model) {
        
        logger.debug("Displaying trips list - page: {}, size: {}, sortBy: {}, sortDir: {}", 
                    page, size, sortBy, sortDir);

        try {
            // Create sort object
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
            Sort sort = Sort.by(direction, sortBy);
            
            // Create pageable object
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // Get trips with pagination
            Page<Trip> tripsPage = tripService.getAllTrips(pageable);
            
            // Format currency for each trip
            for (Trip trip : tripsPage.getContent()) {
                trip.setFormattedCost(currencyService.formatCurrency(trip.getCost()));
                trip.setFormattedCostPerDay(currencyService.formatCurrency(trip.getCostPerDay()));
            }
            
            // Add attributes to model
            model.addAttribute("tripsPage", tripsPage);
            model.addAttribute("trips", tripsPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("pageSize", size);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
            
            // Page metadata
            model.addAttribute("pageTitle", "All Trips");
            model.addAttribute("showPageHeader", true);
            
            // Check if there are no trips
            if (tripsPage.getTotalElements() == 0) {
                model.addAttribute("infoMessage", "No trips found. Add your first trip!");
            }
            
            logger.info("Successfully loaded {} trips for page {}", tripsPage.getNumberOfElements(), page);
            
            return "trips/list";
            
        } catch (Exception e) {
            logger.error("Error loading trips list", e);
            model.addAttribute("errorMessage", "Error loading trips. Please try again.");
            model.addAttribute("trips", List.of());
        }

        return "trips/list";
    }

    /**
     * Display the add trip form
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        logger.debug("Displaying add trip form");
        
        model.addAttribute("trip", new Trip());
        model.addAttribute("pageTitle", "Add New Trip");
        model.addAttribute("showPageHeader", true);
        model.addAttribute("isEdit", false);
        
        return "trips/add";
    }

    /**
     * Handle trip form submission (both add and edit)
     */
    @PostMapping("/save")
    public String saveTrip(
            @Valid @ModelAttribute Trip trip,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.debug("Saving trip: {}", trip);

        // Check for validation errors
        if (result.hasErrors()) {
            logger.warn("Validation errors found: {}", result.getAllErrors());
            
            model.addAttribute("pageTitle", trip.getId() != null ? "Edit Trip" : "Add New Trip");
            model.addAttribute("showPageHeader", true);
            model.addAttribute("isEdit", trip.getId() != null);
            model.addAttribute("errorMessage", "Please correct the errors below.");
            
            return trip.getId() != null ? "trips/edit" : "trips/add";
        }

        try {
            Trip savedTrip = tripService.saveTrip(trip);
            
            String message = trip.getId() != null ? 
                "Trip updated successfully!" : "Trip added successfully!";
            
            redirectAttributes.addFlashAttribute("successMessage", message);
            logger.info("Trip saved successfully with ID: {}", savedTrip.getId());
            
        } catch (Exception e) {
            logger.error("Error saving trip", e);
            
            model.addAttribute("pageTitle", trip.getId() != null ? "Edit Trip" : "Add New Trip");
            model.addAttribute("showPageHeader", true);
            model.addAttribute("isEdit", trip.getId() != null);
            model.addAttribute("errorMessage", "Error saving trip: " + e.getMessage());
            
            return trip.getId() != null ? "trips/edit" : "trips/add";
        }

        return REDIRECT_HOME;
    }

    /**
     * Display the edit trip form
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Displaying edit form for trip ID: {}", id);

        try {
            Trip trip = tripService.getTripById(id);
            
            model.addAttribute("trip", trip);
            model.addAttribute("pageTitle", "Edit Trip");
            model.addAttribute("showPageHeader", true);
            model.addAttribute("isEdit", true);
            
            return "trips/edit";
            
        } catch (TripNotFoundException e) {
            logger.warn("Trip not found for edit: {}", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Trip not found.");
            return REDIRECT_HOME;
        } catch (Exception e) {
            logger.error("Error loading trip for edit", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error loading trip for editing.");
            return REDIRECT_HOME;
        }
    }

    /**
     * Handle trip deletion
     */
    @PostMapping("/delete/{id}")
    public String deleteTrip(@PathVariable Long id, RedirectAttributes redirectAttributes,
                            @RequestHeader(value = "Referer", required = false) String referer) {
        logger.debug("Deleting trip with ID: {}", id);

        try {
            tripService.deleteTrip(id);
            redirectAttributes.addFlashAttribute("successMessage", "Trip deleted successfully!");
            logger.info("Trip deleted successfully with ID: {}", id);
            
        } catch (TripNotFoundException e) {
            logger.warn("Trip not found for deletion: {}", id);
            redirectAttributes.addFlashAttribute("errorMessage", "Trip not found.");
        } catch (Exception e) {
            logger.error("Error deleting trip", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting trip. Please try again.");
        }

        // Redirect back to the referring page if it's the trips list, otherwise go home
        if (referer != null && referer.contains("/trips")) {
            return "redirect:/trips";
        }
        return REDIRECT_HOME;
    }

    /**
     * Handle search functionality
     */
    @GetMapping("/search")
    public String searchTrips(
            @ModelAttribute TripSearchCriteria searchCriteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Model model) {
        
        logger.debug("Searching trips with criteria: {}", searchCriteria);

        try {
            // Validate search criteria
            if (!searchCriteria.isDateRangeValid()) {
                model.addAttribute("errorMessage", "Invalid date range. Start date must be before end date.");
                return listTrips(page, size, sortBy, sortDir, model);
            }

            // Create sort and pageable objects
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
            Sort sort = Sort.by(direction, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // Perform search
            Page<Trip> tripsPage = tripService.searchTrips(searchCriteria, pageable);
            
            // Add attributes to model
            model.addAttribute("tripsPage", tripsPage);
            model.addAttribute("trips", tripsPage.getContent());
            model.addAttribute("searchCriteria", searchCriteria);
            model.addAttribute("currentPage", page);
            model.addAttribute("pageSize", size);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
            
            // Page metadata
            model.addAttribute("pageTitle", "Search Results");
            model.addAttribute("showPageHeader", true);
            
            // Search results message
            if (tripsPage.getTotalElements() == 0) {
                model.addAttribute("infoMessage", "No trips found matching your criteria.");
            } else {
                model.addAttribute("infoMessage", 
                    String.format("Found %d trip(s) matching your criteria.", tripsPage.getTotalElements()));
            }
            
            logger.info("Search completed - found {} trips", tripsPage.getTotalElements());
            
        } catch (Exception e) {
            logger.error("Error performing search", e);
            model.addAttribute("errorMessage", "Error performing search. Please try again.");
            model.addAttribute("trips", List.of());
        }

        return "trips/list";
    }

    /**
     * Clear search filters and redirect to home
     */
    @GetMapping("/search/clear")
    public String clearSearch() {
        logger.debug("Clearing search filters");
        return REDIRECT_HOME;
    }



    /**
     * Display export options page
     */
    @GetMapping("/export-options")
    public String showExportOptions(Model model) {
        logger.debug("Displaying export options page");
        
        model.addAttribute("pageTitle", "Export Data");
        model.addAttribute("showPageHeader", true);
        
        return "trips/export";
    }

    /**
     * Export trips to CSV (default format)
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportTrips(
            @ModelAttribute TripSearchCriteria searchCriteria) {
        return exportTripsInFormat("csv", searchCriteria);
    }

    /**
     * Export trips in specified format
     */
    @GetMapping("/export/{format}")
    public ResponseEntity<byte[]> exportTripsInFormat(
            @PathVariable String format,
            @ModelAttribute TripSearchCriteria searchCriteria) {
        
        logger.debug("Exporting trips to {} with criteria: {}", format.toUpperCase(), searchCriteria);

        try {
            byte[] exportData;
            String filename;
            String contentType;
            
            // Get trips based on criteria
            List<Trip> trips;
            if (searchCriteria.hasAnyCriteria()) {
                trips = tripService.searchTrips(searchCriteria);
            } else {
                trips = tripService.getAllTrips();
            }
            
            // Generate export based on format
            switch (format.toLowerCase()) {
                case "csv":
                    exportData = exportService.exportToCSV(trips);
                    break;
                case "tsv":
                    exportData = exportService.exportToTSV(trips);
                    break;
                case "json":
                    exportData = exportService.exportToJSON(trips);
                    break;
                case "summary":
                    exportData = exportService.exportSummaryToCSV(trips);
                    format = "csv"; // Summary is in CSV format
                    break;
                default:
                    logger.warn("Unsupported export format: {}", format);
                    return ResponseEntity.badRequest().build();
            }
            
            filename = exportService.getExportFilename(format, searchCriteria);
            contentType = exportService.getContentType(format);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(exportData.length);
            
            logger.info("{} export completed - {} bytes for {} trips", 
                       format.toUpperCase(), exportData.length, trips.size());
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(exportData);
                    
        } catch (Exception e) {
            logger.error("Error exporting trips to {}", format.toUpperCase(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Handle exceptions globally for this controller
     */
    @ExceptionHandler(TripNotFoundException.class)
    public String handleTripNotFound(TripNotFoundException e, RedirectAttributes redirectAttributes) {
        logger.warn("Trip not found: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", "Trip not found.");
        return REDIRECT_HOME;
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception e, RedirectAttributes redirectAttributes) {
        logger.error("Unexpected error in TripController", e);
        redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred. Please try again.");
        return REDIRECT_HOME;
    }

    /**
     * Display the enhanced dashboard with comprehensive analytics
     */
    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public String dashboard(Model model) {
        logger.debug("Displaying enhanced dashboard with analytics");
        
        try {
            // Get comprehensive travel statistics with fresh data
            TravelStatistics stats = statisticsService.calculateStatistics();
            
            // Add statistics to model
            model.addAttribute("statistics", stats);
            model.addAttribute("hasTrips", stats.hasTrips());
            model.addAttribute("hasEnoughData", stats.hasEnoughDataForAnalytics());
            
            // Get monthly spending trends for charts (fresh data)
            List<MonthlyTrend> monthlyTrends = statisticsService.getMonthlySpendingTrends();
            model.addAttribute("monthlyTrends", monthlyTrends);
            
            // Get destination insights (fresh data)
            List<DestinationInsight> destinationInsights = statisticsService.getTopDestinations();
            model.addAttribute("destinationInsights", destinationInsights);
            
            // Get cost distribution (fresh data)
            Map<String, Long> costDistribution = statisticsService.getCostDistribution();
            model.addAttribute("costDistribution", costDistribution);
            
            // Add page metadata
            model.addAttribute("pageTitle", "Travel Dashboard");
            model.addAttribute("showPageHeader", true);
            
            logger.info("Dashboard loaded with {} trips, {} destinations, {} monthly trends, {} destination insights", 
                       stats.getTotalTrips(), stats.getUniqueDestinations(), 
                       monthlyTrends != null ? monthlyTrends.size() : 0,
                       destinationInsights != null ? destinationInsights.size() : 0);
            
            return "dashboard";
            
        } catch (Exception e) {
            logger.error("Error loading dashboard", e);
            model.addAttribute("errorMessage", "Unable to load dashboard data. Please try again.");
            model.addAttribute("pageTitle", "Travel Dashboard");
            return "dashboard";
        }
    }

    /**
     * Display travel insights and recommendations
     */
    @GetMapping("/insights")
    public String insights(Model model) {
        logger.debug("Displaying travel insights and recommendations");
        
        try {
            // Get comprehensive travel statistics
            TravelStatistics stats = statisticsService.calculateStatistics();
            
            if (!stats.hasEnoughDataForAnalytics()) {
                model.addAttribute("insufficientData", true);
                model.addAttribute("totalTrips", stats.getTotalTrips());
            } else {
                // Get detailed insights
                model.addAttribute("statistics", stats);
                model.addAttribute("monthlyTrends", statisticsService.getMonthlySpendingTrends());
                model.addAttribute("destinationInsights", statisticsService.getTopDestinations());
                model.addAttribute("costDistribution", statisticsService.getCostDistribution());
            }
            
            // Add page metadata
            model.addAttribute("pageTitle", "Travel Insights");
            model.addAttribute("showPageHeader", true);
            
            return "insights";
            
        } catch (Exception e) {
            logger.error("Error loading insights", e);
            model.addAttribute("errorMessage", "Unable to load insights. Please try again.");
            model.addAttribute("pageTitle", "Travel Insights");
            return "insights";
        }
    }
}