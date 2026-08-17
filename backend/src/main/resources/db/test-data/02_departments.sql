-- Sample Departments Data
-- Run this script to insert sample departments into the database

-- Insert Departments
INSERT INTO departments (id, name, code, description, status, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440010', 'Science', 'SCI', 'Science and Technology Department', 'ACTIVE', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440011', 'Arts', 'ART', 'Arts and Humanities Department', 'ACTIVE', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440012', 'Commercial', 'COM', 'Business and Commerce Department', 'ACTIVE', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440013', 'Technical', 'TEC', 'Technical and Vocational Department', 'ACTIVE', NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440014', 'General Studies', 'GEN', 'General Studies Department', 'ACTIVE', NOW(), NOW());

-- Verify insertion
SELECT id, name, code, status FROM departments;
