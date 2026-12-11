CREATE DATABASE IF NOT EXISTS civicconnect_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE civicconnect_db;

-- Hibernate creates tables. This file provides explicit schema/bootstrap for MySQL administration.
CREATE TABLE IF NOT EXISTS categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL UNIQUE,
  description VARCHAR(255),
  active BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT IGNORE INTO categories(name,description) VALUES
('Potholes','Road surface holes'),
('Garbage','Waste and litter'),
('Streetlights','Street light faults'),
('Water leakage','Pipe or supply leakage'),
('Drainage','Blocked drainage'),
('Damaged roads','Road damage'),
('Public sanitation','Public sanitation issues');
