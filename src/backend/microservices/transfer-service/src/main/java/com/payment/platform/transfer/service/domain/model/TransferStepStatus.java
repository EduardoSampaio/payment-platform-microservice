package com.payment.platform.transfer.service.domain.model;

/**
 * Represents the status of a transfer step.
 */
public enum TransferStepStatus {
    PENDING, // The transfer step is pending and has not yet been processed.
    PROCESSING, // The transfer step is currently being processed.
    SUCCESS, // The transfer step has completed successfully.
    FAILED, // The transfer step has failed and will not be retried.
    SKIPPED, // The transfer step has been skipped and will not be processed.
    COMPENSATING, // The transfer step is currently being compensated.
    COMPENSATED // The transfer step has been compensated.
}
