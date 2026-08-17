-- Master Test Data Script for SICMSS (MySQL)
-- This script runs all test data inserts in the correct order
-- Run this script to populate the database with sample data

-- Database: sicmss_db
-- Host: localhost:3306
-- User: sicmss_app

-- IMPORTANT: Run scripts in this order:
-- 1. 01_academic_years.sql
-- 2. 02_departments.sql
-- 3. 03_classes.sql
-- 4. Students should be created via API (see SAMPLE_DATA_GUIDE.md)

-- Run Academic Years
SOURCE 01_academic_years.sql;

-- Run Departments
SOURCE 02_departments.sql;

-- Run Classes
SOURCE 03_classes.sql;

-- Verification Queries
SELECT 'Academic Years:' as section;
SELECT id, name, start_date, end_date, status FROM academic_years;

SELECT 'Departments:' as section;
SELECT id, name, code, status FROM departments;

SELECT 'Classes:' as section;
SELECT sc.id, sc.name, sc.code, d.name as department_name, sc.capacity, sc.status 
FROM school_classes sc 
JOIN departments d ON sc.department_id = d.id 
ORDER BY d.name, sc.name;

-- Note: Students should be created via the API endpoint POST /api/students/register
-- This ensures proper user account creation and password generation
