-- Banking Management System — Database Schema
-- Matches docs/erd (Users -> Accounts -> Transactions / Expenses)
-- Written for MySQL syntax (AUTO_INCREMENT). Adjust to SERIAL/IDENTITY if
-- you end up using PostgreSQL instead.

CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;

-- ============================================================
-- USERS
-- ============================================================
CREATE TABLE users (
    user_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name     VARCHAR(50)  NOT NULL,
    last_name      VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_users_email UNIQUE (email)          -- enforces FR-19
);

-- ============================================================
-- ACCOUNTS
-- ============================================================
CREATE TABLE accounts (
    account_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    account_number  VARCHAR(20) NOT NULL,
    balance         DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    status          VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_accounts_number UNIQUE (account_number),
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_accounts_status
        CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    CONSTRAINT chk_accounts_balance_nonnegative
        CHECK (balance >= 0)                          -- enforces FR-08 at the DB level too
);

-- ============================================================
-- TRANSACTIONS
-- One row per side of an operation: a transfer produces two rows
-- (TRANSFER_OUT for the sender, TRANSFER_IN for the recipient).
-- See docs/sequence-diagram-transfer.mmd
-- ============================================================
CREATE TABLE transactions (
    transaction_id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id                BIGINT NOT NULL,
    counterparty_account_id   BIGINT NULL,
    type                       VARCHAR(20) NOT NULL,
    amount                     DECIMAL(15,2) NOT NULL,
    description                VARCHAR(255),
    created_at                 TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id)
        REFERENCES accounts(account_id) ON DELETE CASCADE,
    CONSTRAINT fk_transactions_counterparty FOREIGN KEY (counterparty_account_id)
        REFERENCES accounts(account_id) ON DELETE SET NULL,
    CONSTRAINT chk_transactions_type
        CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'TRANSFER_IN')),
    CONSTRAINT chk_transactions_amount_positive
        CHECK (amount > 0)
);

-- Index to make "view transaction history" (FR-12) and
-- "search/filter transactions" (FR-13) fast per account.
CREATE INDEX idx_transactions_account_created
    ON transactions (account_id, created_at DESC);

-- ============================================================
-- EXPENSES
-- ============================================================
CREATE TABLE expenses (
    expense_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id     BIGINT NOT NULL,
    category       VARCHAR(50) NOT NULL,
    amount         DECIMAL(15,2) NOT NULL,
    description    VARCHAR(255),
    expense_date   DATE NOT NULL,

    CONSTRAINT fk_expenses_account FOREIGN KEY (account_id)
        REFERENCES accounts(account_id) ON DELETE CASCADE,
    CONSTRAINT chk_expenses_amount_positive
        CHECK (amount > 0)
);

CREATE INDEX idx_expenses_account_date
    ON expenses (account_id, expense_date DESC);

-- ============================================================
-- LOGIN ATTEMPTS (audit log, FR-21)
-- Lightweight table, not part of the original ERD's four core
-- entities but needed to satisfy FR-21 without a full admin dashboard.
-- ============================================================
CREATE TABLE login_attempts (
    attempt_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    email        VARCHAR(100) NOT NULL,
    successful   BOOLEAN NOT NULL,
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
