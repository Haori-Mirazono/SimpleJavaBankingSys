-- ============================================================
--  Simple Banking System — Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

-- Users (authentication)
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    failed_attempts INT NOT NULL DEFAULT 0,
    is_locked   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Clients (profile linked 1:1 to users)
CREATE TABLE IF NOT EXISTS clients (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT NOT NULL UNIQUE,
    first_name    VARCHAR(50) NOT NULL,
    middle_name   VARCHAR(50),
    last_name     VARCHAR(50) NOT NULL,
    suffix        VARCHAR(3),
    gender        VARCHAR(15) NOT NULL,
    date_of_birth DATE NOT NULL,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Addresses
CREATE TABLE IF NOT EXISTS addresses (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id       BIGINT NOT NULL,
    address_line_1  VARCHAR(255) NOT NULL,
    address_line_2  VARCHAR(255),
    city            VARCHAR(100) NOT NULL,
    province        VARCHAR(100) NOT NULL,
    zip_code        VARCHAR(15) NOT NULL,
    region          VARCHAR(100) NOT NULL,
    country         VARCHAR(100) NOT NULL DEFAULT 'Philippines',
    FOREIGN KEY (client_id) REFERENCES clients(id)
);

-- Contact Details
CREATE TABLE IF NOT EXISTS contact_details (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id       BIGINT NOT NULL,
    email_address   VARCHAR(100),
    mobile_number   VARCHAR(11) NOT NULL UNIQUE,
    FOREIGN KEY (client_id) REFERENCES clients(id)
);

-- Accounts
CREATE TABLE IF NOT EXISTS accounts (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id   BIGINT NOT NULL,
    number      VARCHAR(20) NOT NULL UNIQUE,
    name        VARCHAR(150) NOT NULL,
    balance     DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES clients(id)
);

-- Transactions
CREATE TABLE IF NOT EXISTS transactions (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id           BIGINT NOT NULL,
    transaction_number  VARCHAR(50) NOT NULL UNIQUE,
    type                ENUM('DEPOSIT','WITHDRAW','TRANSFER') NOT NULL,
    amount              DECIMAL(15, 2) NOT NULL,
    sent_from           VARCHAR(150) NOT NULL,
    sent_to             VARCHAR(150) NOT NULL,
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES clients(id)
);

-- Cards
CREATE TABLE IF NOT EXISTS cards (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_id  BIGINT NOT NULL,
    card_number VARCHAR(20) NOT NULL UNIQUE,
    card_type   ENUM('DEBIT','CREDIT') NOT NULL,
    expiry_date DATE NOT NULL,
    status      ENUM('ACTIVE','BLOCKED','EXPIRED') NOT NULL DEFAULT 'ACTIVE',
    issued_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);

-- Sessions
CREATE TABLE IF NOT EXISTS sessions (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id   BIGINT NOT NULL,
    token       VARCHAR(255) NOT NULL UNIQUE,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    expires_at  DATETIME NOT NULL,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (client_id) REFERENCES clients(id)
);

-- Audit Trail (tracks all tables generically)
CREATE TABLE IF NOT EXISTS audit_trail (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_name       VARCHAR(100) NOT NULL,
    record_id        BIGINT NOT NULL,
    action           ENUM('INSERT','UPDATE','DELETE') NOT NULL,
    old_value        TEXT,
    new_value        TEXT,
    performed_by     BIGINT,
    performed_by_role VARCHAR(50),
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (performed_by) REFERENCES users(id)
);
