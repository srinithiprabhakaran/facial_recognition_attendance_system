-- Schema matching DatabaseManager.java DDL
-- This will create a database and tables that the application expects.
-- WARNING: This will DROP the database if it exists (data will be lost).

DROP DATABASE IF EXISTS `facialrecognizationattendancesystem`;
CREATE DATABASE `facialrecognizationattendancesystem`
	DEFAULT CHARACTER SET = utf8mb4
	DEFAULT COLLATE = utf8mb4_unicode_ci;
USE `facialrecognizationattendancesystem`;

-- Users table (matches DatabaseManager.createUsersTable)
CREATE TABLE IF NOT EXISTS `users` (
	`id` INT NOT NULL AUTO_INCREMENT,
	`name` VARCHAR(255) NOT NULL,
	`user_id` VARCHAR(100) NOT NULL,
	`template_path` VARCHAR(255),
	`face_data` LONGBLOB,
	`created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`last_access` TIMESTAMP NULL DEFAULT NULL,
	`is_active` TINYINT(1) DEFAULT 1,
	PRIMARY KEY (`id`),
	UNIQUE KEY `ux_users_userid` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Authentication logs (matches DatabaseManager.createAuthLogsTable)
CREATE TABLE IF NOT EXISTS `auth_logs` (
	`id` INT NOT NULL AUTO_INCREMENT,
	`user_id` VARCHAR(100),
	`timestamp` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`result` VARCHAR(100) NOT NULL,
	`confidence` DOUBLE,
	`ip_address` VARCHAR(100),
	`details` TEXT,
	PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Attendance table (matches DatabaseManager.createAttendanceTable)
CREATE TABLE IF NOT EXISTS `attendance` (
	`id` INT NOT NULL AUTO_INCREMENT,
	`user_id` VARCHAR(100),
	`name` VARCHAR(255),
	`timestamp` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`status` VARCHAR(50),
	PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Alternative: if you prefer to keep existing DB and just add missing columns,
-- run these ALTER statements instead of dropping the DB:
--
-- ALTER TABLE users ADD COLUMN IF NOT EXISTS user_id VARCHAR(100) UNIQUE;
-- ALTER TABLE users ADD COLUMN IF NOT EXISTS template_path VARCHAR(255);
-- ALTER TABLE users ADD COLUMN IF NOT EXISTS face_data LONGBLOB;
-- ALTER TABLE users ADD COLUMN IF NOT EXISTS last_access TIMESTAMP NULL DEFAULT NULL;
--
-- ALTER TABLE auth_logs ADD COLUMN IF NOT EXISTS timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
-- ALTER TABLE auth_logs ADD COLUMN IF NOT EXISTS result VARCHAR(100);
-- ALTER TABLE auth_logs ADD COLUMN IF NOT EXISTS confidence DOUBLE;
-- ALTER TABLE auth_logs ADD COLUMN IF NOT EXISTS ip_address VARCHAR(100);

-- Note: MySQL versions older than 8.0 may not support "IF NOT EXISTS" on ADD COLUMN
-- so remove "IF NOT EXISTS" if your server rejects it.

