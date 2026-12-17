-- V1: Create institutions and users tables
-- Approved by owner: 2026-12-17

CREATE TABLE IF NOT EXISTS institutions (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    code       VARCHAR(50)  NOT NULL UNIQUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

INSERT INTO institutions (name, code)
SELECT 'Acropolis Institute of Technology and Research', 'AITR'
WHERE NOT EXISTS (SELECT 1 FROM institutions WHERE code = 'AITR');

CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL    PRIMARY KEY,
    institution_id  BIGINT       REFERENCES institutions(id),
    username        VARCHAR(100) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(20)  NOT NULL CHECK (role IN ('COMMITTEE','HOD','ADMIN')),
    display_name    VARCHAR(255),
    failed_attempts INT          NOT NULL DEFAULT 0,
    locked_until    TIMESTAMPTZ,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_role     ON users(role);
