-- Sample Classes Data
-- Run this script to insert sample classes into the database
-- Note: This script uses the department IDs from 02_departments.sql

-- Insert Classes for Science Department (SCI)
INSERT INTO school_classes (id, name, code, description, status, department_id, capacity, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440100', 'Grade 10 Science', 'G10-SCI', 'Grade 10 Science Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440010', 40, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440101', 'Grade 11 Science', 'G11-SCI', 'Grade 11 Science Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440010', 40, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440102', 'Grade 12 Science', 'G12-SCI', 'Grade 12 Science Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440010', 35, NOW(), NOW());

-- Insert Classes for Arts Department (ART)
INSERT INTO school_classes (id, name, code, description, status, department_id, capacity, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440110', 'Grade 10 Arts', 'G10-ART', 'Grade 10 Arts Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440011', 40, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440111', 'Grade 11 Arts', 'G11-ART', 'Grade 11 Arts Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440011', 40, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440112', 'Grade 12 Arts', 'G12-ART', 'Grade 12 Arts Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440011', 35, NOW(), NOW());

-- Insert Classes for Commercial Department (COM)
INSERT INTO school_classes (id, name, code, description, status, department_id, capacity, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440120', 'Grade 10 Commercial', 'G10-COM', 'Grade 10 Commercial Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440012', 40, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440121', 'Grade 11 Commercial', 'G11-COM', 'Grade 11 Commercial Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440012', 40, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440122', 'Grade 12 Commercial', 'G12-COM', 'Grade 12 Commercial Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440012', 35, NOW(), NOW());

-- Insert Classes for Technical Department (TEC)
INSERT INTO school_classes (id, name, code, description, status, department_id, capacity, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440130', 'Grade 10 Technical', 'G10-TEC', 'Grade 10 Technical Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440013', 30, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440131', 'Grade 11 Technical', 'G11-TEC', 'Grade 11 Technical Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440013', 30, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440132', 'Grade 12 Technical', 'G12-TEC', 'Grade 12 Technical Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440013', 25, NOW(), NOW());

-- Insert Classes for General Studies Department (GEN)
INSERT INTO school_classes (id, name, code, description, status, department_id, capacity, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440140', 'Grade 10 General', 'G10-GEN', 'Grade 10 General Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440014', 45, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440141', 'Grade 11 General', 'G11-GEN', 'Grade 11 General Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440014', 45, NOW(), NOW()),
('550e8400-e29b-41d4-a716-446655440142', 'Grade 12 General', 'G12-GEN', 'Grade 12 General Class', 'ACTIVE', '550e8400-e29b-41d4-a716-446655440014', 40, NOW(), NOW());

-- Verify insertion
SELECT sc.id, sc.name, sc.code, d.name as department_name, sc.capacity, sc.status 
FROM school_classes sc 
JOIN departments d ON sc.department_id = d.id 
ORDER BY d.name, sc.name;
