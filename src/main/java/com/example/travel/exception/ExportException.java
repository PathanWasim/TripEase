package com.example.travel.exception;

/**
 * Custom exception for export-related errors.
 * Thrown when data export operations fail.
 */
public class ExportException extends RuntimeException {

    private final String exportFormat;
    private final int recordCount;

    /**
     * Constructor with message only
     * @param message the error message
     */
    public ExportException(String message) {
        super(message);
        this.exportFormat = null;
        this.recordCount = 0;
    }

    /**
     * Constructor with message and export details
     * @param message the error message
     * @param exportFormat the format that failed to export
     * @param recordCount the number of records being exported
     */
    public ExportException(String message, String exportFormat, int recordCount) {
        super(message);
        this.exportFormat = exportFormat;
        this.recordCount = recordCount;
    }

    /**
     * Constructor with message and cause
     * @param message the error message
     * @param cause the underlying cause
     */
    public ExportException(String message, Throwable cause) {
        super(message, cause);
        this.exportFormat = null;
        this.recordCount = 0;
    }

    /**
     * Constructor with full details
     * @param message the error message
     * @param exportFormat the format that failed to export
     * @param recordCount the number of records being exported
     * @param cause the underlying cause
     */
    public ExportException(String message, String exportFormat, int recordCount, Throwable cause) {
        super(message, cause);
        this.exportFormat = exportFormat;
        this.recordCount = recordCount;
    }

    /**
     * Get the export format that failed
     * @return the export format, or null if not specified
     */
    public String getExportFormat() {
        return exportFormat;
    }

    /**
     * Get the number of records being exported
     * @return the record count
     */
    public int getRecordCount() {
        return recordCount;
    }

    /**
     * Get a detailed error message including export context
     * @return formatted error message with context
     */
    public String getDetailedMessage() {
        StringBuilder sb = new StringBuilder(getMessage());
        
        if (exportFormat != null) {
            sb.append(" (Format: ").append(exportFormat.toUpperCase()).append(")");
        }
        
        if (recordCount > 0) {
            sb.append(" (Records: ").append(recordCount).append(")");
        }
        
        return sb.toString();
    }
}