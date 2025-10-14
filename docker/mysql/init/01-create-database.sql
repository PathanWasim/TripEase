-- MySQL initialization script for TripEase
-- Creates additional databases and users for different environments

-- Create production database
CREATE DATABASE IF NOT EXISTS tripease_prod;

-- Create test database
CREATE DATABASE IF NOT EXISTS tripease_test;

-- Grant permissions to the user for all databases
GRANT ALL PRIVILEGES ON tripease_dev.* TO 'tripease_user'@'%';
GRANT ALL PRIVILEGES ON tripease_prod.* TO 'tripease_user'@'%';
GRANT ALL PRIVILEGES ON tripease_test.* TO 'tripease_user'@'%';

-- Flush privileges to ensure they take effect
FLUSH PRIVILEGES;

-- Display created databases
SHOW DATABASES;