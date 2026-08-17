-- SICMSS Offline-First Sync Support Migration
-- Version: 1
-- Description: Add synchronization infrastructure for offline-first functionality

-- Create sync_queue table
CREATE TABLE IF NOT EXISTS sync_queue (
    sync_id VARCHAR(36) PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(36) NOT NULL,
    action_type VARCHAR(10) NOT NULL,
    payload JSON NOT NULL,
    sync_status VARCHAR(20) DEFAULT 'PENDING',
    retry_count INT DEFAULT 0,
    error_message TEXT,
    client_timestamp TIMESTAMP NULL,
    server_timestamp TIMESTAMP NULL,
    created_by VARCHAR(36),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL,
    deleted_at TIMESTAMP NULL,
    processed_at TIMESTAMP NULL,
    INDEX idx_sync_status (sync_status),
    INDEX idx_entity_type (entity_type),
    INDEX idx_created_date (created_at),
    INDEX idx_entity_id (entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add sync fields to attendance table
ALTER TABLE attendance 
ADD COLUMN IF NOT EXISTS sync_version BIGINT DEFAULT 1,
ADD COLUMN IF NOT EXISTS last_synced_at TIMESTAMP NULL,
ADD COLUMN IF NOT EXISTS sync_source VARCHAR(10) DEFAULT 'SERVER';

-- Add sync fields to grades table
ALTER TABLE grades 
ADD COLUMN IF NOT EXISTS sync_version BIGINT DEFAULT 1,
ADD COLUMN IF NOT EXISTS last_synced_at TIMESTAMP NULL,
ADD COLUMN IF NOT EXISTS sync_source VARCHAR(10) DEFAULT 'SERVER';

-- Add sync fields to payments table
ALTER TABLE payments 
ADD COLUMN IF NOT EXISTS sync_version BIGINT DEFAULT 1,
ADD COLUMN IF NOT EXISTS last_synced_at TIMESTAMP NULL,
ADD COLUMN IF NOT EXISTS sync_source VARCHAR(10) DEFAULT 'SERVER';

-- Add indexes for sync operations
CREATE INDEX IF NOT EXISTS idx_attendance_sync ON attendance(sync_version, last_synced_at);
CREATE INDEX IF NOT EXISTS idx_grades_sync ON grades(sync_version, last_synced_at);
CREATE INDEX IF NOT EXISTS idx_payments_sync ON payments(sync_version, last_synced_at);
