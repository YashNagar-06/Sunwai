-- V2: audit_log, alerts, guest_sessions
-- Phase 3 — Authentication, roles, lockout, guest sessions

CREATE TABLE audit_log (
    id           BIGSERIAL PRIMARY KEY,
    actor_user_id BIGINT REFERENCES users(id),
    action       VARCHAR(100) NOT NULL,
    target_ref   VARCHAR(255),
    ip           VARCHAR(45),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE alerts (
    id               BIGSERIAL PRIMARY KEY,
    type             VARCHAR(50) NOT NULL,
    subject_user_id  BIGINT REFERENCES users(id),
    ip               VARCHAR(45),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    acknowledged_by  BIGINT REFERENCES users(id),
    acknowledged_at  TIMESTAMPTZ
);

CREATE TABLE guest_sessions (
    id         VARCHAR(64) PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_audit_log_actor   ON audit_log(actor_user_id);
CREATE INDEX idx_audit_log_created ON audit_log(created_at);
CREATE INDEX idx_alerts_subject    ON alerts(subject_user_id);
CREATE INDEX idx_guest_sessions_expires ON guest_sessions(expires_at);
