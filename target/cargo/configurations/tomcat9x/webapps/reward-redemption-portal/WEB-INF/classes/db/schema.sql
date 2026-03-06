-- ============================================================
-- Reward Redemption Portal - Database Schema
-- PostgreSQL 12+
-- ============================================================

-- Bank Systems table
CREATE TABLE IF NOT EXISTS bank_systems (
    id          BIGSERIAL       PRIMARY KEY,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    api_key     VARCHAR(255)    NOT NULL UNIQUE,
    active      BOOLEAN         NOT NULL DEFAULT TRUE,
    ip_whitelist TEXT,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_bank_systems_api_key ON bank_systems (api_key);

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL       PRIMARY KEY,
    username        VARCHAR(100)    NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    bank_id         BIGINT          NOT NULL REFERENCES bank_systems(id),
    reward_points   NUMERIC(10, 2)  NOT NULL DEFAULT 0.00 CHECK (reward_points >= 0),
    account_locked  BOOLEAN         NOT NULL DEFAULT FALSE,
    lock_until      TIMESTAMP,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    last_login_at   TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);
CREATE INDEX IF NOT EXISTS idx_users_bank_id  ON users (bank_id);

-- Login Attempts table
CREATE TABLE IF NOT EXISTS login_attempts (
    id          BIGSERIAL       PRIMARY KEY,
    username    VARCHAR(100)    NOT NULL,
    success     BOOLEAN         NOT NULL,
    ip_address  VARCHAR(45),
    timestamp   TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_login_attempts_username  ON login_attempts (username);
CREATE INDEX IF NOT EXISTS idx_login_attempts_timestamp ON login_attempts (timestamp);

-- ============================================================
-- Requirement 4: Catalog Browsing
-- ============================================================

-- Categories table
CREATE TABLE IF NOT EXISTS categories (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL UNIQUE,
    description     VARCHAR(500),
    display_order   INT             NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_categories_display_order ON categories (display_order);

-- Items table
CREATE TABLE IF NOT EXISTS items (
    id              BIGSERIAL           PRIMARY KEY,
    category_id     BIGINT              NOT NULL REFERENCES categories(id),
    name            VARCHAR(255)        NOT NULL,
    description     VARCHAR(2000),
    image_url       VARCHAR(500),
    points_required NUMERIC(10, 2)      NOT NULL CHECK (points_required > 0),
    available       BOOLEAN             NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP           NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_items_category_id ON items (category_id);
CREATE INDEX IF NOT EXISTS idx_items_available    ON items (available);

-- ============================================================
-- Requirement 6: Item Redemption
-- ============================================================

-- Redemptions table
CREATE TABLE IF NOT EXISTS redemptions (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL REFERENCES users(id),
    item_id         BIGINT          NOT NULL REFERENCES items(id),
    transaction_id  VARCHAR(30)     NOT NULL UNIQUE,
    points_deducted NUMERIC(10, 2)  NOT NULL CHECK (points_deducted > 0),
    redeemed_at     TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_redemptions_user_id     ON redemptions (user_id);
CREATE INDEX IF NOT EXISTS idx_redemptions_redeemed_at ON redemptions (redeemed_at DESC);
