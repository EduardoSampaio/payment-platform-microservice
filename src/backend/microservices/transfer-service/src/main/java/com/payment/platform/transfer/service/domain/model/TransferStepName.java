package com.payment.platform.transfer.service.domain.model;

/**
 * Enum representing the names of the steps involved in a transfer process.
 *
 */
public enum TransferStepName {
    VALIDATE_SOURCE_ACCOUNT, // The step to validate the source account before proceeding with the transfer.
    VALIDATE_DESTINATION_ACCOUNT,// The step to validate the destination account before proceeding with the transfer.
    DEBIT_SOURCE_ACCOUNT, // The step to debit the source account as part of the transfer process.
    CREDIT_DESTINATION_ACCOUNT, // The step to credit the destination account as part of the transfer process.
    COMPENSATE_SOURCE_DEBIT, // The step to compensate for a debit made to the source account in case of a failure in the transfer process.
    FINALIZE_TRANSFER // The final step to complete the transfer process, marking it as successful or failed based on the outcome of previous steps.
}