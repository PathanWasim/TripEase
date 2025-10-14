-- PostgreSQL initialization script for TripEase
-- Creates additional databases for different environments

-- Create production database
CREATE DATABASE tripease_prod OWNER tripease_user;

-- Create test database
CREATE DATABASE tripease_test OWNER tripease_user;

-- Grant all privileges on the databases
GRANT ALL PRIVILEGES ON DATABASE tripease_dev TO tripease_user;
GRANT ALL PRIVILEGES ON DATABASE tripease_prod TO tripease_user;
GRANT ALL PRIVILEGES ON DATABASE tripease_test TO tripease_user;

-- Display created databases
\l