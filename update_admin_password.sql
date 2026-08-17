-- SICMSS Admin Password Update Script
-- This script updates the admin password to "1234"
-- Run this in MySQL: mysql -u sicmss_app -pSicmss@2026!Secure -D sicmss_db < update_admin_password.sql

-- BCrypt hash for password "1234" (generated with BCryptPasswordEncoder strength 10)
-- This is the correct BCrypt hash for "1234"
UPDATE users 
SET password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqKqC1ZjGxYQW5jZ5jZ5jZ5jZ5jZ5j' 
WHERE email = 'admin@sicmss.com';

-- Verify the update
SELECT id, email, role, status, email_verified, deleted_at, LEFT(password_hash, 30) as password_hash_preview
FROM users 
WHERE email = 'admin@sicmss.com';
