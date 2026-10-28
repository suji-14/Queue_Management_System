-- ==========================================================
-- Queue Management System (QMS) - Database Setup Script
-- File: Database/schema.sql
-- Database: queue_db
-- ==========================================================

-- Step 1: Create Database if not exists
CREATE DATABASE IF NOT EXISTS queue_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE queue_db;

-- ----------------------------------------------------------
-- Step 2: Admins Table
-- Stores administrator credentials with securely hashed passwords.
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------
-- Step 3: Tokens Table
-- Stores customer queue tokens, statuses, and tracking timestamps.
-- Allowed statuses: WAITING, IN_PROGRESS, COMPLETED, CANCELLED.
-- Phone numbers are stored strictly as strings.
-- access_token is a unique key for verifying customer token ownership.
-- ----------------------------------------------------------
CREATE TABLE IF NOT EXISTS tokens (
    token_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    access_token VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tokens_status (status, token_id),
    INDEX idx_tokens_phone (phone_number),
    INDEX idx_tokens_access (access_token)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------
-- Step 4: Seed Initial Administrator Account
-- Username: admin
-- Default Password: admin123 (Securely hashed with BCrypt, cost factor 10)
-- ----------------------------------------------------------
INSERT INTO admins (username, password_hash)
VALUES ('admin', '$2a$10$UrXq7YepXHH3bE26ihFNlejnWIqezz4/RMH/OFr.DL5krq.byAEDK')
ON DUPLICATE KEY UPDATE username = 'admin';
