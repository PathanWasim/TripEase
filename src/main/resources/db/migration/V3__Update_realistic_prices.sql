-- Update sample data with realistic Indian travel costs
-- This migration updates existing trips with more realistic pricing

UPDATE trips SET cost = 185000.00 WHERE destination = 'Paris, France';
UPDATE trips SET cost = 220000.00 WHERE destination = 'Tokyo, Japan';
UPDATE trips SET cost = 165000.00 WHERE destination = 'New York, USA';
UPDATE trips SET cost = 175000.00 WHERE destination = 'London, UK';
UPDATE trips SET cost = 145000.00 WHERE destination = 'Rome, Italy';
UPDATE trips SET cost = 35000.00 WHERE destination = 'Barcelona, Spain';
UPDATE trips SET cost = 28000.00 WHERE destination = 'Amsterdam, Netherlands';
UPDATE trips SET cost = 285000.00 WHERE destination = 'Sydney, Australia';
UPDATE trips SET cost = 95000.00 WHERE destination = 'Dubai, UAE';
UPDATE trips SET cost = 75000.00 WHERE destination = 'Bali, Indonesia';

-- Add some additional Indian destinations with realistic costs
INSERT INTO trips (destination, start_date, end_date, cost, created_at, updated_at) VALUES
('Rajasthan, India', '2024-03-10', '2024-03-17', 42000.00, '2024-03-15 09:30:00', '2024-03-15 09:30:00'),
('Himachal Pradesh, India', '2024-05-25', '2024-06-02', 38000.00, '2024-03-20 14:15:00', '2024-03-20 14:15:00');