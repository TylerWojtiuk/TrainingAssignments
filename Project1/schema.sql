/* Banking Management System: database setup */

CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

CREATE TABLE IF NOT EXISTS customers (
    customer_id   INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(15)
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number BIGINT PRIMARY KEY,
    customer_id    INT NOT NULL,
    account_type   VARCHAR(20) NOT NULL,
    balance        DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_date   DATE NOT NULL,
    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    CONSTRAINT chk_account_type
        CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    CONSTRAINT chk_balance_not_negative
        CHECK (balance >= 0)
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id        INT AUTO_INCREMENT PRIMARY KEY,
    account_number        BIGINT NOT NULL,
    transaction_type      VARCHAR(20) NOT NULL,
    amount                DECIMAL(12,2) NOT NULL,
    transaction_reference VARCHAR(50),
    transaction_date      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_number) REFERENCES accounts(account_number),
    CONSTRAINT chk_transaction_type
        CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_DEBIT', 'TRANSFER_CREDIT')),
    CONSTRAINT chk_amount_positive
        CHECK (amount > 0)
);

/* To confirm the setup worked, run:
   USE banking_db;
   SHOW TABLES;
*/
