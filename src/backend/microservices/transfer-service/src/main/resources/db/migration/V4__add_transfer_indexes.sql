CREATE INDEX idx_transfers_source_account
    ON transfers(source_account_id);

CREATE INDEX idx_transfers_destination_account
    ON transfers(destination_account_id);

CREATE INDEX idx_transfers_status
    ON transfers(status);

CREATE INDEX idx_transfer_attempts_transfer
    ON transfer_attempts(transfer_id);

CREATE INDEX idx_transfer_changes_transfer
    ON transfer_changes(transfer_id);