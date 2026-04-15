-- ============================================================
--  GymPro — Gym Management System
--  Database Schema
--  Run: mysql -u root -p < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS gym_db;
USE gym_db;

-- ------------------------------------------------------------
-- Admin (login)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50)  UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

-- ------------------------------------------------------------
-- Members
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS members (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    name      VARCHAR(100) NOT NULL,
    email     VARCHAR(100),
    phone     VARCHAR(15),
    address   TEXT,
    dob       DATE,
    gender    ENUM('Male','Female','Other') DEFAULT 'Male',
    join_date DATE DEFAULT (CURRENT_DATE),
    status    ENUM('Active','Inactive') DEFAULT 'Active'
);

-- ------------------------------------------------------------
-- Trainers
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS trainers (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    name           VARCHAR(100) NOT NULL,
    email          VARCHAR(100),
    phone          VARCHAR(15),
    specialization VARCHAR(100),
    salary         DECIMAL(10,2) DEFAULT 0.00
);

-- ------------------------------------------------------------
-- Membership Plans
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS membership_plans (
    id               INT PRIMARY KEY AUTO_INCREMENT,
    name             VARCHAR(100) NOT NULL,
    duration_months  INT NOT NULL DEFAULT 1,
    price            DECIMAL(10,2) NOT NULL,
    description      TEXT
);

-- ------------------------------------------------------------
-- Member ↔ Plan subscriptions
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS member_plans (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    member_id  INT NOT NULL,
    plan_id    INT NOT NULL,
    start_date DATE NOT NULL,
    end_date   DATE NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(id)          ON DELETE CASCADE,
    FOREIGN KEY (plan_id)   REFERENCES membership_plans(id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Attendance
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS attendance (
    id        INT PRIMARY KEY AUTO_INCREMENT,
    member_id INT NOT NULL,
    check_in  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Payments
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    member_id      INT NOT NULL,
    amount         DECIMAL(10,2) NOT NULL,
    payment_date   DATE DEFAULT (CURRENT_DATE),
    payment_method ENUM('Cash','Card','UPI','Bank Transfer') DEFAULT 'Cash',
    notes          TEXT,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);

-- ============================================================
-- Seed Data
-- ============================================================

-- Default admin (username: admin  |  password: admin123)
INSERT INTO admins (username, password) VALUES ('admin','admin123')
    ON DUPLICATE KEY UPDATE password = 'admin123';

-- Membership Plans
INSERT INTO membership_plans (name, duration_months, price, description) VALUES
    ('Basic Monthly',    1,  999.00, 'Access to gym equipment and basic facilities'),
    ('Standard Quarterly', 3,2499.00, 'All Basic features + locker access'),
    ('Premium Annual',  12, 7999.00, 'All features + personal trainer sessions'),
    ('Student Monthly',  1,  699.00, 'Special discounted plan for students')
    ON DUPLICATE KEY UPDATE name = name;

-- Sample Trainers
INSERT INTO trainers (name, email, phone, specialization, salary) VALUES
    ('Rahul Sharma',  'rahul@gym.com',   '9876543210', 'Weight Training',    25000.00),
    ('Priya Mehta',   'priya@gym.com',   '9123456780', 'Yoga & Flexibility',  22000.00),
    ('Arjun Verma',   'arjun@gym.com',   '9988776655', 'Cardio & CrossFit',  27000.00)
    ON DUPLICATE KEY UPDATE name = name;

-- Sample Members
INSERT INTO members (name, email, phone, gender, join_date, status) VALUES
    ('Amit Patil',   'amit@example.com',   '9011223344', 'Male',   '2025-01-10', 'Active'),
    ('Sneha Joshi',  'sneha@example.com',  '9022334455', 'Female', '2025-02-15', 'Active'),
    ('Rohan Mishra', 'rohan@example.com',  '9033445566', 'Male',   '2025-03-01', 'Inactive')
    ON DUPLICATE KEY UPDATE name = name;
