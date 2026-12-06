CREATE TABLE transfer_attempts
(
    id             UUID PRIMARY KEY,

    transfer_id    UUID        NOT NULL,

    attempt_number INTEGER     NOT NULL,

    status         VARCHAR(40) NOT NULL,

    started_at     TIMESTAMPTZ NOT NULL,
    finished_at    TIMESTAMPTZ,

    error_code     VARCHAR(100),
    error_message  TEXT,

    CONSTRAINT fk_attempt_transfer
        FOREIGN KEY (transfer_id)
            REFERENCES transfers (id),

    CONSTRAINT uk_transfer_attempt
        UNIQUE (transfer_id, attempt_number),

    CONSTRAINT chk_attempt_number
        CHECK (attempt_number > 0)
);