-- Create trips table for Travel Management System
-- This migration creates the main trips table with all necessary columns and constraints

CREATE TABLE trips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    destination VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    cost DECIMAL(12,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_trips_cost_positive CHECK (cost > 0),
    CONSTRAINT chk_trips_dates_valid CHECK (start_date <= end_date),
    CONSTRAINT chk_trips_destination_not_empty CHECK (TRIM(destination) != '')
);

-- Create indexes for better query performance
CREATE INDEX idx_trips_start_date ON trips(start_date);
CREATE INDEX idx_trips_end_date ON trips(end_date);
CREATE INDEX idx_trips_destination ON trips(destination);
CREATE INDEX idx_trips_cost ON trips(cost);
CREATE INDEX idx_trips_created_at ON trips(created_at);

-- Create composite indexes for common query patterns
CREATE INDEX idx_trips_date_range ON trips(start_date, end_date);
CREATE INDEX idx_trips_destination_dates ON trips(destination, start_date, end_date);