CREATE TABLE transfers
(
    id                     UUID PRIMARY KEY,

    source_account_id      UUID           NOT NULL,
    destination_account_id UUID           NOT NULL,

    amount                 NUMERIC(19, 2) NOT NULL,

    status                 VARCHAR(40)    NOT NULL,

    version                BIGINT         NOT NULL DEFAULT 0,

    created_at             TIMESTAMPTZ    NOT NULL,
    updated_at             TIMESTAMPTZ,

    CONSTRAINT chk_transfer_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transfer_accounts
        CHECK (source_account_id <> destination_account_id)
);