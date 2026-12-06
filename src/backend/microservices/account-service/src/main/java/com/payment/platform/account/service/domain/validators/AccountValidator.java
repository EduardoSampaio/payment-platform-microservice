package com.payment.platform.account.service.domain.validators;

import com.payment.platform.account.service.domain.entity.AccountType;
import com.payment.platform.account.service.domain.exceptions.DomainException;

import java.util.UUID;
import java.util.regex.Pattern;

public class AccountValidator {

    public static final String ACCOUNT_NUMBER_FORMAT = "[0-9]{5}-[0-9]";
    public static final String BRANCH_CODE_FORMAT = "[0-9]{4}";

    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile(ACCOUNT_NUMBER_FORMAT);
    private static final Pattern BRANCH_CODE_PATTERN = Pattern.compile(BRANCH_CODE_FORMAT);

    public static void validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            throw new DomainException("Account number cannot be null or empty");
        }
        if (!ACCOUNT_NUMBER_PATTERN.matcher(accountNumber).matches()) {
            throw new DomainException("Account number must follow the format 99999-9");
        }
    }

    public static void validateBranchCode(String branchCode) {
        if (branchCode == null || branchCode.isEmpty()) {
            throw new DomainException("Branch code cannot be null or empty");
        }

        if (!BRANCH_CODE_PATTERN.matcher(branchCode).matches()) {
            throw new DomainException("Branch code must follow the format 9999");
        }
    }

    public static void validateCustomerId(UUID customerId) {
        if (customerId == null) {
            throw new DomainException("Customer id cannot be null");
        }
    }

    public static void validateAccountType(AccountType accountType) {
        if (accountType == null) {
            throw new DomainException("Account type cannot be null");
        }
    }
}
