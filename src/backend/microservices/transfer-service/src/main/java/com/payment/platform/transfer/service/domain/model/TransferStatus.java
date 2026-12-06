package com.payment.platform.transfer.service.domain.model;
/**
 * Represents the status of a transfer.
 */
public enum TransferStatus {
    PENDING, // The transfer is pending and has not yet been processed.
    PROCESSING, // The transfer is currently being processed.
    COMPLETED, // The transfer has been successfully completed.
    FAILED, // The transfer has failed and will not be retried.
    CANCELLED, // The transfer has been cancelled and will not be processed.
    REQUIRES_RECONCILIATION //  The transfer requires reconciliation due to discrepancies or issues that need to be resolved before it can be completed.
}
