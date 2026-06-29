CREATE TABLE IF NOT EXISTS audit_decision (
    claim_id     VARCHAR(64) PRIMARY KEY,
    employee_id  VARCHAR(64)  NOT NULL,
    category     VARCHAR(64),
    amount       NUMERIC(12,2),
    decision     VARCHAR(16)  NOT NULL,
    reasoning    TEXT,
    flags        TEXT,
    decided_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
