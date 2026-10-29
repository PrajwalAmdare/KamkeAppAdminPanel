-- ========================================================================
-- Promotional Partner Referral Module - Database Migration Script
-- Version: V1
-- Target Database: MySQL 5.7+ / 8.0+
-- ========================================================================

-- 1. Users table additions: referral_code (unique, nullable), referred_by_user_id (nullable), referral_code_used
ALTER TABLE users 
    ADD COLUMN IF NOT EXISTS referral_code VARCHAR(50) NULL,
    ADD COLUMN IF NOT EXISTS referred_by_user_id BIGINT NULL,
    ADD COLUMN IF NOT EXISTS referral_code_used VARCHAR(50) NULL;

-- Indexes on users
CREATE INDEX idx_users_referral_code ON users (referral_code);
CREATE INDEX idx_users_referred_by_user_id ON users (referred_by_user_id);
CREATE INDEX idx_users_referral_code_used ON users (referral_code_used);

-- 2. Membership Payments table
CREATE TABLE IF NOT EXISTS membership_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    plan_id BIGINT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    type VARCHAR(20) NOT NULL COMMENT 'ACTIVATION | RENEWAL',
    source VARCHAR(20) NOT NULL COMMENT 'GATEWAY | REFERRAL_BALANCE',
    status VARCHAR(30) NOT NULL,
    order_id VARCHAR(100) NULL,
    payment_id VARCHAR(100) NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_membership_payments_user (user_id),
    INDEX idx_membership_payments_status (status),
    INDEX idx_membership_payments_payment_id (payment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Membership table enhancements for existing schema compatibility
ALTER TABLE user_membership 
    ADD COLUMN IF NOT EXISTS payment_type VARCHAR(20) NULL,
    ADD COLUMN IF NOT EXISTS payment_source VARCHAR(20) NULL;

CREATE INDEX idx_user_membership_user_status ON user_membership (userId, status);
CREATE INDEX idx_user_membership_payment_id ON user_membership (paymentId);

-- 3. Append-Only Referral Ledger table
CREATE TABLE IF NOT EXISTS referral_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    source_user_id BIGINT NULL,
    membership_payment_id BIGINT NULL,
    type VARCHAR(30) NOT NULL COMMENT 'CREDIT_COMMISSION | DEBIT_WITHDRAWAL | DEBIT_MEMBERSHIP | REVERSAL',
    amount DECIMAL(15, 2) NOT NULL,
    commission_percent DECIMAL(5, 2) NULL,
    balance_after DECIMAL(15, 2) NOT NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_referral_ledger_user_created (user_id, created_at),
    INDEX idx_referral_ledger_membership_payment (membership_payment_id),
    INDEX idx_referral_ledger_source_user (source_user_id),
    UNIQUE KEY uq_ledger_payment_type (membership_payment_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Withdrawal Requests table
CREATE TABLE IF NOT EXISTS withdrawal_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    status VARCHAR(30) NOT NULL COMMENT 'PENDING | PROCESSING | PROCESSED | FAILED',
    razorpay_payout_id VARCHAR(100) NULL,
    failure_reason VARCHAR(255) NULL,
    requested_at DATETIME NOT NULL,
    processed_at DATETIME NULL,
    request_date DATETIME NULL,
    INDEX idx_withdrawal_user_status (user_id, status),
    INDEX idx_withdrawal_payout_id (razorpay_payout_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Compatibility updates for legacy withdrawal_request table if present
ALTER TABLE withdrawal_request 
    ADD COLUMN IF NOT EXISTS razorpay_payout_id VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS failure_reason VARCHAR(255) NULL,
    ADD COLUMN IF NOT EXISTS requested_at DATETIME NULL,
    ADD COLUMN IF NOT EXISTS processed_at DATETIME NULL;

-- 5. Notifications and Device Tokens tables
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NULL,
    type VARCHAR(50) NULL,
    title VARCHAR(255) NULL,
    message TEXT NULL,
    data TEXT NULL,
    read_flag BOOLEAN DEFAULT FALSE,
    is_read BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    INDEX idx_notifications_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS device_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(512) NOT NULL,
    device_type VARCHAR(50) DEFAULT 'ANDROID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_device_tokens_user (user_id),
    UNIQUE KEY uq_device_token (token(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Legacy notification table compatibility
ALTER TABLE notification 
    ADD COLUMN IF NOT EXISTS type VARCHAR(50) NULL,
    ADD COLUMN IF NOT EXISTS data TEXT NULL,
    ADD COLUMN IF NOT EXISTS read_flag BOOLEAN DEFAULT FALSE;

-- 6. App Settings table and Seed data
CREATE TABLE IF NOT EXISTS app_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    value VARCHAR(255) NOT NULL,
    description VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO app_settings (setting_key, value, description)
SELECT 'commission_percent', '20', 'Promotional partner commission percentage'
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'commission_percent');

INSERT INTO app_settings (setting_key, value, description)
SELECT 'withdrawal_start_day', '1', 'Monthly withdrawal window starting day (1-31)'
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'withdrawal_start_day');

INSERT INTO app_settings (setting_key, value, description)
SELECT 'withdrawal_end_day', '5', 'Monthly withdrawal window ending day (1-31)'
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'withdrawal_end_day');

INSERT INTO app_settings (setting_key, value, description)
SELECT 'min_withdrawal', '100', 'Minimum withdrawal amount in INR'
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'min_withdrawal');

INSERT INTO app_settings (setting_key, value, description)
SELECT 'admin_referral_code', 'KAMKEADMIN', 'Default Admin referral code used when no referral is entered'
WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'admin_referral_code');
