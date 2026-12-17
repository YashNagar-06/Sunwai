-- V3: complaints, evidence, complaint_status_history
-- Phase 4 — Complaint filing, evidence upload, status tracking
-- Approved by owner before applying

-- NOTE: PostgreSQL native ENUMs are intentionally NOT used here.
-- VARCHAR with CHECK constraints give Flyway-safe migrations (no ALTER TYPE needed)
-- and cleaner JPA mapping without custom converters.

CREATE TABLE complaints (
    id                  BIGSERIAL    PRIMARY KEY,
    institution_id      BIGINT       REFERENCES institutions(id),
    reference_no        VARCHAR(30)  NOT NULL UNIQUE,
    kind                VARCHAR(10)  NOT NULL CHECK (kind IN ('COMPLAINT','WITNESS')),
    category            VARCHAR(50)  NOT NULL,
    location            VARCHAR(255) NOT NULL,
    incident_at         TIMESTAMPTZ,
    severity_suggestion VARCHAR(20),
    severity_reason     VARCHAR(500),
    status              VARCHAR(30)  NOT NULL DEFAULT 'RECEIVED'
                            CHECK (status IN (
                                'RECEIVED','ACKNOWLEDGED','UNDER_REVIEW',
                                'INFO_REQUESTED','ESCALATED','RESOLVED',
                                'CLOSED','REOPENED'
                            )),
    hod_visible         BOOLEAN      NOT NULL DEFAULT FALSE,
    consent_at          TIMESTAMPTZ  NOT NULL,
    status_code_hash    VARCHAR(255) NOT NULL,
    pin_hash            VARCHAR(255) NOT NULL,
    assigned_to         BIGINT       REFERENCES users(id),
    backup_to           BIGINT       REFERENCES users(id),
    -- Encrypted fields: AES-256-GCM, base64(nonce+ciphertext+tag)
    -- Plain column type; encryption is handled in Java, not by DB
    enc_description     TEXT,
    enc_accused         TEXT,
    enc_victim          TEXT,
    enc_scholar_id      TEXT,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE evidence (
    id           BIGSERIAL    PRIMARY KEY,
    complaint_id BIGINT       NOT NULL REFERENCES complaints(id),
    enc_path     TEXT         NOT NULL,
    mime         VARCHAR(100) NOT NULL,
    size_bytes   BIGINT       NOT NULL,
    sha256       VARCHAR(64)  NOT NULL,
    review_flag  VARCHAR(50),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE complaint_status_history (
    id           BIGSERIAL     PRIMARY KEY,
    complaint_id BIGINT        NOT NULL REFERENCES complaints(id),
    from_status  VARCHAR(30),
    to_status    VARCHAR(30)   NOT NULL,
    actor        VARCHAR(100)  NOT NULL,
    note         VARCHAR(1000),
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_complaints_reference ON complaints(reference_no);
CREATE INDEX idx_complaints_status    ON complaints(status);
CREATE INDEX idx_complaints_assigned  ON complaints(assigned_to);
CREATE INDEX idx_evidence_complaint   ON evidence(complaint_id);
CREATE INDEX idx_history_complaint    ON complaint_status_history(complaint_id);
