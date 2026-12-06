CREATE TABLE transfer_changes
(
    id          UUID PRIMARY KEY,

    transfer_id UUID         NOT NULL,
    attempt_id  UUID,

    field_name  VARCHAR(100) NOT NULL,

    old_value   TEXT,
    new_value   TEXT,

    changed_at  TIMESTAMPTZ  NOT NULL,

    CONSTRAINT fk_change_transfer
        FOREIGN KEY (transfer_id)
            REFERENCES transfers (id),

    CONSTRAINT fk_change_attempt
        FOREIGN KEY (attempt_id)
            REFERENCES transfer_attempts (id)
);