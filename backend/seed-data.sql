-- SICMSS Database Seed Data
-- Password for all users: Admin@12345

-- DEPARTMENTS
INSERT INTO departments (id, name, code, status) VALUES
('dept_001', 'Science Department', 'SCI', 'ACTIVE'),
('dept_002', 'Arts Department', 'ART', 'ACTIVE'),
('dept_003', 'Business Department', 'BUS', 'ACTIVE'),
('dept_004', 'Primary Department', 'PRI', 'ACTIVE'),
('dept_005', 'ICT Department', 'ICT', 'ACTIVE');

-- GRADES
INSERT INTO grades (id, name, level, status) VALUES
('grade_001', 'Grade 1', 1, 'ACTIVE'),
('grade_002', 'Grade 2', 2, 'ACTIVE'),
('grade_003', 'Grade 3', 3, 'ACTIVE'),
('grade_004', 'Grade 4', 4, 'ACTIVE'),
('grade_005', 'Grade 5', 5, 'ACTIVE');

-- CLASSES
INSERT INTO classes (id, name, grade_id, capacity, status) VALUES
('class_001', 'Grade 1A', 'grade_001', 30, 'ACTIVE'),
('class_002', 'Grade 2A', 'grade_002', 30, 'ACTIVE'),
('class_003', 'Grade 3A', 'grade_003', 30, 'ACTIVE'),
('class_004', 'Grade 4A', 'grade_004', 30, 'ACTIVE'),
('class_005', 'Grade 5A', 'grade_005', 30, 'ACTIVE');

-- USERS (placeholder hashes - replace with real bcrypt hashes)
INSERT INTO users (id, email, username, password_hash, first_name, last_name, role, status) VALUES
('user_sa_001', 'superadmin1@sicmss.com', 'superadmin1', 'HASH_HERE', 'John', 'Smith', 'SUPER_ADMIN', 'ACTIVE'),
('user_sa_002', 'superadmin2@sicmss.com', 'superadmin2', 'HASH_HERE', 'Jane', 'Doe', 'SUPER_ADMIN', 'ACTIVE'),
('user_sca_001', 'schooladmin1@sicmss.com', 'schooladmin1', 'HASH_HERE', 'Robert', 'Taylor', 'SCHOOL_ADMIN', 'ACTIVE'),
('user_t_001', 'teacher1@sicmss.com', 'teacher1', 'HASH_HERE', 'Christopher', 'Harris', 'TEACHER', 'ACTIVE'),
('user_s_001', 'student1@sicmss.com', 'student1', 'HASH_HERE', 'James', 'Lewis', 'STUDENT', 'ACTIVE'),
('user_p_001', 'parent1@sicmss.com', 'parent1', 'HASH_HERE', 'Thomas', 'Wright', 'PARENT', 'ACTIVE');
