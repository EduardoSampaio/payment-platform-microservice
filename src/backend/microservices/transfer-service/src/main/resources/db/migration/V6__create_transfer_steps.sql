CREATE TABLE transfer_steps
(
    id                  UUID PRIMARY KEY,
    transfer_attempt_id UUID         NOT NULL,
    step_name           VARCHAR(100) NOT NULL,
    status              VARCHAR(40)  NOT NULL,
    started_at          TIMESTAMPTZ,
    finished_at         TIMESTAMPTZ,
    error_code          VARCHAR(100),
    error_message       TEXT,

    CONSTRAINT fk_step_transfer_attempt
        FOREIGN KEY (transfer_attempt_id)
            REFERENCES transfer_attempts (id),

    CONSTRAINT uk_transfer_attempt_step
        UNIQUE (transfer_attempt_id, step_name)
);

CREATE INDEX idx_transfer_steps_attempt
    ON transfer_steps(transfer_attempt_id);

CREATE INDEX idx_transfer_steps_status
    ON transfer_steps(status);

CREATE INDEX idx_transfer_steps_name
    ON transfer_steps(step_name);