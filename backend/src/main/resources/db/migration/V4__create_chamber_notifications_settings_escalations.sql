-- V4: Chamber messages, notifications, settings, escalations

CREATE TABLE chamber_messages (
    id                     BIGSERIAL   PRIMARY KEY,
    complaint_id           BIGINT      NOT NULL REFERENCES complaints(id),
    sender                 VARCHAR(10) NOT NULL CHECK (sender IN ('REPORTER','STAFF')),
    staff_user_id          BIGINT      REFERENCES users(id),
    enc_body               TEXT        NOT NULL,
    attachment_evidence_id BIGINT      REFERENCES evidence(id),
    created_at             TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE notifications (
    id             BIGSERIAL   PRIMARY KEY,
    target_role    VARCHAR(20) NOT NULL,
    complaint_ref  VARCHAR(30) NOT NULL,
    type           VARCHAR(50) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    read_at        TIMESTAMPTZ
);

CREATE TABLE settings (
    key        VARCHAR(100) PRIMARY KEY,
    value      TEXT         NOT NULL,
    updated_by BIGINT       REFERENCES users(id),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE escalations (
    id           BIGSERIAL    PRIMARY KEY,
    complaint_id BIGINT       NOT NULL REFERENCES complaints(id),
    level        VARCHAR(20)  NOT NULL,
    reason       VARCHAR(500),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    resolved_at  TIMESTAMPTZ
);

CREATE INDEX idx_chamber_complaint    ON chamber_messages(complaint_id);
CREATE INDEX idx_notifications_role   ON notifications(target_role, read_at);
CREATE INDEX idx_escalations_complaint ON escalations(complaint_id);
