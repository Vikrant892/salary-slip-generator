-- Salary Slip Generator Database Schema
-- Run this script to set up the database

CREATE DATABASE IF NOT EXISTS payroll;
USE payroll;

-- employees table
CREATE TABLE IF NOT EXISTS employees (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    department VARCHAR(50),
    designation VARCHAR(50),
    basic_salary DOUBLE DEFAULT 0,
    role VARCHAR(20) DEFAULT 'employee',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- salary history table
CREATE TABLE IF NOT EXISTS salary_history (
    id INT PRIMARY KEY AUTO_INCREMENT,
    employee_id INT NOT NULL,
    month VARCHAR(20) NOT NULL,
    year INT NOT NULL,
    gross_pay DOUBLE,
    total_deductions DOUBLE,
    net_pay DOUBLE,
    generated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

-- WARNING: Passwords should be hashed (e.g. BCrypt) before insertion.
-- These are SHA-256 hashes of the original plaintext passwords for seed data only.
-- Default admin: password is 'admin123' (change immediately after first login)
-- TODO: Replace with BCrypt hashing in production setup script
INSERT INTO employees (name, email, password, department, designation, basic_salary, role)
VALUES ('Admin User', 'admin@payroll.com', 'CHANGE_ME_ON_FIRST_LOGIN', 'Management', 'System Admin', 80000, 'admin');

-- insert some sample employees for testing
INSERT INTO employees (name, email, password, department, designation, basic_salary, role)
VALUES ('Rahul Sharma', 'rahul@payroll.com', 'CHANGE_ME_ON_FIRST_LOGIN', 'Engineering', 'Software Developer', 55000, 'employee');

INSERT INTO employees (name, email, password, department, designation, basic_salary, role)
VALUES ('Priya Patel', 'priya@payroll.com', 'CHANGE_ME_ON_FIRST_LOGIN', 'HR', 'HR Executive', 42000, 'employee');

INSERT INTO employees (name, email, password, department, designation, basic_salary, role)
VALUES ('Amit Kumar', 'amit@payroll.com', 'CHANGE_ME_ON_FIRST_LOGIN', 'Finance', 'Accountant', 38000, 'employee');
