-- Create trips table for Travel Management System (PostgreSQL)
-- This migration creates the main trips table with all necessary columns and constraints

CREATE TABLE trips (
    id BIGSERIAL PRIMARY KEY,
    destination VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    cost DECIMAL(12,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_trips_cost_positive CHECK (cost > 0),
    CONSTRAINT chk_trips_dates_valid CHECK (start_date <= end_date),
    CONSTRAINT chk_trips_destination_not_empty CHECK (TRIM(destination) != '')
);

-- Create function to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create trigger to automatically update updated_at on row updates
CREATE TRIGGER update_trips_updated_at 
    BEFORE UPDATE ON trips 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- Create indexes for better query performance
CREATE INDEX idx_trips_start_date ON trips(start_date);
CREATE INDEX idx_trips_end_date ON trips(end_date);
CREATE INDEX idx_trips_destination ON trips(destination);
CREATE INDEX idx_trips_cost ON trips(cost);
CREATE INDEX idx_trips_created_at ON trips(created_at);

-- Create composite indexes for common query patterns
CREATE INDEX idx_trips_date_range ON trips(start_date, end_date);
CREATE INDEX idx_trips_destination_dates ON trips(destination, start_date, end_date);

-- Create partial indexes for common filters
CREATE INDEX idx_trips_future ON trips(start_date) WHERE start_date > CURRENT_DATE;
CREATE INDEX idx_trips_past ON trips(end_date) WHERE end_date < CURRENT_DATE;
CREATE INDEX idx_trips_active ON trips(start_date, end_date) 
    WHERE start_date <= CURRENT_DATE AND end_date >= CURRENT_DATE;