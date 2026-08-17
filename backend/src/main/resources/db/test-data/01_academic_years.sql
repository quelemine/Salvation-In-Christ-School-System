-- Sample Academic Years Data (MySQL)
-- Run this script to insert sample academic years into the database

-- Insert Academic Years
INSERT INTO academic_years (id, name, start_date, end_date, status, description, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440001', '2024-2025', '2024-09-01', '2025-07-31', 'ACTIVE', 'Current academic year 2024-2025', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440002', '2025-2026', '2025-09-01', '2026-07-31', 'UPCOMING', 'Next academic year 2025-2026', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440003', '2023-2024', '2023-09-01', '2024-07-31', 'INACTIVE', 'Previous academic year 2023-2024', NOW(), NOW());

-- Verify insertion
SELECT id, name, start_date, end_date, status FROM academic_years;
