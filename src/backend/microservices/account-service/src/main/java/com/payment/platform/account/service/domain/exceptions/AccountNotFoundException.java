package com.payment.platform.account.service.domain.exceptions;

import java.util.UUID;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(UUID accountId) {
        super("Account not found: " + accountId);
    }

    public AccountNotFoundException(String accountNumber, String branchCode) {
        super("Account not found for account number and branch code");
    }
}
