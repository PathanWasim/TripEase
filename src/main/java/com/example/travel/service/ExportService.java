package com.example.travel.service;

import com.example.travel.dto.TripSearchCriteria;
import com.example.travel.model.Trip;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for handling various export formats for trip data.
 * Supports CSV, TSV, and JSON export formats.
 */
@Service
public class ExportService {

    private static final Logger logger = LoggerFactory.getLogger(ExportService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TripServiceInterface tripService;

    @Autowired
    public ExportService(TripServiceInterface tripService) {
        this.tripService = tripService;
    }

    /**
     * Export trips to CSV format
     */
    public byte[] exportToCSV(List<Trip> trips) {
        logger.debug("Exporting {} trips to CSV", trips.size());
        return generateDelimitedFile(trips, ",", "CSV");
    }

    /**
     * Export trips to CSV with search criteria
     */
    public byte[] exportToCSV(TripSearchCriteria criteria) {
        List<Trip> trips = tripService.searchTrips(criteria);
        return exportToCSV(trips);
    }

    /**
     * Export all trips to CSV
     */
    public byte[] exportAllToCSV() {
        List<Trip> trips = tripService.getAllTrips();
        return exportToCSV(trips);
    }

    /**
     * Export trips to TSV (Tab-Separated Values) format
     */
    public byte[] exportToTSV(List<Trip> trips) {
        logger.debug("Exporting {} trips to TSV", trips.size());
        return generateDelimitedFile(trips, "\t", "TSV");
    }

    /**
     * Export trips to JSON format
     */
    public byte[] exportToJSON(List<Trip> trips) {
        logger.debug("Exporting {} trips to JSON", trips.size());
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(outputStream)) {
            
            writer.println("{");
            writer.println("  \"trips\": [");
            
            for (int i = 0; i < trips.size(); i++) {
                Trip trip = trips.get(i);
                writer.println("    {");
                writer.printf("      \"id\": %d,%n", trip.getId());
                writer.printf("      \"destination\": \"%s\",%n", escapeJsonString(trip.getDestination()));
                writer.printf("      \"startDate\": \"%s\",%n", trip.getStartDate().format(DATE_FORMATTER));
                writer.printf("      \"endDate\": \"%s\",%n", trip.getEndDate().format(DATE_FORMATTER));
                writer.printf("      \"cost\": %.2f,%n", trip.getCost());
                writer.printf("      \"durationDays\": %d,%n", trip.getTripDurationDays());
                writer.printf("      \"createdAt\": \"%s\",%n", trip.getCreatedAt().format(DATETIME_FORMATTER));
                writer.printf("      \"updatedAt\": \"%s\"%n", trip.getUpdatedAt().format(DATETIME_FORMATTER));
                
                if (i < trips.size() - 1) {
                    writer.println("    },");
                } else {
                    writer.println("    }");
                }
            }
            
            writer.println("  ],");
            writer.printf("  \"totalTrips\": %d,%n", trips.size());
            writer.printf("  \"totalCost\": %.2f,%n", trips.stream().map(Trip::getCost).reduce(BigDecimal.ZERO, BigDecimal::add));
            writer.printf("  \"exportedAt\": \"%s\"%n", java.time.LocalDateTime.now().format(DATETIME_FORMATTER));
            writer.println("}");
            
            writer.flush();
            logger.info("JSON export completed for {} trips", trips.size());
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            logger.error("Error generating JSON export", e);
            throw new RuntimeException("Failed to generate JSON export", e);
        }
    }

    /**
     * Export trips summary statistics to CSV
     */
    public byte[] exportSummaryToCSV(List<Trip> trips) {
        logger.debug("Exporting summary statistics for {} trips to CSV", trips.size());
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(outputStream)) {
            
            // Write summary header
            writer.println("Trip Summary Statistics");
            writer.println("Generated on," + java.time.LocalDateTime.now().format(DATETIME_FORMATTER));
            writer.println();
            
            // Write summary statistics
            writer.println("Metric,Value");
            writer.println("Total Trips," + trips.size());
            
            if (!trips.isEmpty()) {
                BigDecimal totalCost = trips.stream().map(Trip::getCost).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal avgCost = totalCost.divide(BigDecimal.valueOf(trips.size()), 2, java.math.RoundingMode.HALF_UP);
                long totalDays = trips.stream().mapToLong(Trip::getTripDurationDays).sum();
                
                writer.printf("Total Cost,%.2f%n", totalCost);
                writer.printf("Average Cost,%.2f%n", avgCost);
                writer.printf("Total Days,%.0f%n", (double) totalDays);
                writer.printf("Average Duration,%.1f%n", (double) totalDays / trips.size());
                
                // Most expensive trip
                Trip mostExpensive = trips.stream().max((t1, t2) -> t1.getCost().compareTo(t2.getCost())).orElse(null);
                if (mostExpensive != null) {
                    writer.printf("Most Expensive Trip,%s (%.2f)%n", mostExpensive.getDestination(), mostExpensive.getCost());
                }
                
                // Least expensive trip
                Trip leastExpensive = trips.stream().min((t1, t2) -> t1.getCost().compareTo(t2.getCost())).orElse(null);
                if (leastExpensive != null) {
                    writer.printf("Least Expensive Trip,%s (%.2f)%n", leastExpensive.getDestination(), leastExpensive.getCost());
                }
            }
            
            writer.println();
            writer.println("Detailed Trip Data");
            writer.println("ID,Destination,Start Date,End Date,Cost,Duration (Days),Cost per Day,Created At");
            
            // Write detailed trip data
            for (Trip trip : trips) {
                BigDecimal costPerDay = trip.getCost().divide(BigDecimal.valueOf(trip.getTripDurationDays()), 2, java.math.RoundingMode.HALF_UP);
                writer.printf("%d,%s,%s,%s,%.2f,%d,%.2f,%s%n",
                        trip.getId(),
                        escapeCSVField(trip.getDestination()),
                        trip.getStartDate().format(DATE_FORMATTER),
                        trip.getEndDate().format(DATE_FORMATTER),
                        trip.getCost(),
                        trip.getTripDurationDays(),
                        costPerDay,
                        trip.getCreatedAt().format(DATETIME_FORMATTER)
                );
            }
            
            writer.flush();
            logger.info("Summary CSV export completed for {} trips", trips.size());
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            logger.error("Error generating summary CSV export", e);
            throw new RuntimeException("Failed to generate summary CSV export", e);
        }
    }

    /**
     * Generate delimited file (CSV or TSV)
     */
    private byte[] generateDelimitedFile(List<Trip> trips, String delimiter, String format) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(outputStream)) {
            
            // Write header
            writer.println(String.join(delimiter, 
                "ID", "Destination", "Start Date", "End Date", "Cost", "Duration (Days)", "Cost per Day", "Created At", "Updated At"));
            
            // Write trip data
            for (Trip trip : trips) {
                BigDecimal costPerDay = trip.getCost().divide(BigDecimal.valueOf(trip.getTripDurationDays()), 2, java.math.RoundingMode.HALF_UP);
                
                String[] fields = {
                    trip.getId().toString(),
                    delimiter.equals(",") ? escapeCSVField(trip.getDestination()) : trip.getDestination(),
                    trip.getStartDate().format(DATE_FORMATTER),
                    trip.getEndDate().format(DATE_FORMATTER),
                    String.format("%.2f", trip.getCost()),
                    String.valueOf(trip.getTripDurationDays()),
                    String.format("%.2f", costPerDay),
                    trip.getCreatedAt().format(DATETIME_FORMATTER),
                    trip.getUpdatedAt().format(DATETIME_FORMATTER)
                };
                
                writer.println(String.join(delimiter, fields));
            }
            
            writer.flush();
            logger.info("{} export completed for {} trips", format, trips.size());
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            logger.error("Error generating {} export", format, e);
            throw new RuntimeException("Failed to generate " + format + " export", e);
        }
    }

    /**
     * Escape CSV field to handle commas and quotes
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

    /**
     * Escape JSON string
     */
    private String escapeJsonString(String str) {
        if (str == null) {
            return "";
        }
        
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    /**
     * Get appropriate filename for export
     */
    public String getExportFilename(String format, TripSearchCriteria criteria) {
        String timestamp = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String prefix = (criteria != null && criteria.hasAnyCriteria()) ? "filtered_trips" : "all_trips";
        return String.format("%s_%s.%s", prefix, timestamp, format.toLowerCase());
    }

    /**
     * Get content type for export format
     */
    public String getContentType(String format) {
        switch (format.toLowerCase()) {
            case "csv":
                return "text/csv";
            case "tsv":
                return "text/tab-separated-values";
            case "json":
                return "application/json";
            default:
                return "application/octet-stream";
        }
    }
}