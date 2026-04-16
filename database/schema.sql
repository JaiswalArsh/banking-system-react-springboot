-- ============================================================
-- Banking Management System - Database Schema
-- Database: MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

-- ============================================================
-- TABLE: users
-- Stores login credentials and role info
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    full_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(15),
    role        ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active   BOOLEAN DEFAULT TRUE
);

-- ============================================================
-- TABLE: accounts
-- Stores bank account details linked to users
-- ============================================================
CREATE TABLE IF NOT EXISTS accounts (
    account_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    account_type   ENUM('SAVINGS', 'CURRENT') DEFAULT 'SAVINGS',
    balance        DECIMAL(15,2) DEFAULT 0.00,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE: transactions
-- Stores all financial operations
-- ============================================================
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id   INT AUTO_INCREMENT PRIMARY KEY,
    account_id       INT NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT') NOT NULL,
    amount           DECIMAL(15,2) NOT NULL,
    balance_after    DECIMAL(15,2) NOT NULL,
    description      VARCHAR(255),
    reference_id     INT DEFAULT NULL,   -- references another transaction (transfer pair)
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

-- Admin user (password: admin123)
INSERT INTO users (username, password, email, full_name, phone, role) VALUES
('admin', 'admin123', 'admin@bank.com', 'System Administrator', '9000000000', 'ADMIN');

-- Regular users (password: password123)
INSERT INTO users (username, password, email, full_name, phone, role) VALUES
('arsh_jaiswal',  'password123', 'arsh@example.com',  'Arsh Jaiswal',  '9876543210', 'USER'),
('umang',     'password123', 'umang@example.com', 'Umang Kumar', '9812345678', 'USER'),
('abir',     'password123', 'abir@example.com', 'Abir', '9998887776', 'USER');

-- Accounts
INSERT INTO accounts (user_id, account_number, account_type, balance) VALUES
(2, 'ACC0001000001', 'SAVINGS',  45000.00),
(3, 'ACC0001000002', 'SAVINGS',  72500.00),
(4, 'ACC0001000003', 'CURRENT', 120000.00);

-- Sample transactions
INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description) VALUES
(1, 'DEPOSIT',    50000.00, 50000.00, 'Initial deposit'),
(1, 'WITHDRAWAL',  5000.00, 45000.00, 'ATM withdrawal'),
(2, 'DEPOSIT',    75000.00, 75000.00, 'Salary credit'),
(2, 'WITHDRAWAL',  2500.00, 72500.00, 'Bill payment'),
(3, 'DEPOSIT',   120000.00,120000.00, 'Business deposit');
