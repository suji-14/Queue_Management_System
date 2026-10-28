-- ==========================================================
-- Queue Management System (QMS) - Database Setup Script
-- Designed for Capstone Project / Sujitha RS
-- Database: queue_db
-- ==========================================================

CREATE DATABASE IF NOT EXISTS queue_db;
USE queue_db;

-- ----------------------------------------------------------
-- Table: queue
-- Stores all generated tokens and their lifecycle states.
-- Statuses: 'Waiting' -> 'Serving' -> 'Completed' (or 'Cancelled')
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS queue (
    id INT AUTO_INCREMENT PRIMARY KEY,
    token_number INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL DEFAULT 'Guest',
    service_type VARCHAR(100) NOT NULL,
    queue_status VARCHAR(30) NOT NULL DEFAULT 'Waiting',
    counter_number INT DEFAULT 1,
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    served_time DATETIME DEFAULT NULL,
    completed_time DATETIME DEFAULT NULL
);

-- Index for fast FIFO queries (status and creation order)
CREATE INDEX idx_queue_status_time ON queue (queue_status, id);
