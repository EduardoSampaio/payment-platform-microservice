package com.payment.platform.transfer.service.domain.model;

/**
 * Represents the status of a transfer attempt.
 */
public enum TransferAttemptStatus  {
    STARTED, // The transfer attempt has started processing.
    SUCCESS, // The transfer attempt has completed successfully.
    FAILED, // The transfer attempt has failed.
    COMPENSATING, // The transfer attempt is in the process of compensating for a previous failure.
    COMPENSATED// The transfer attempt has completed the compensation process.
}
