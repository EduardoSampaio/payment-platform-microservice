package com.payment.platform.account.service.domain.validators;

import com.payment.platform.account.service.domain.entity.AccountType;
import com.payment.platform.account.service.domain.exceptions.DomainException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class AccountValidatorTest {

    @Test
    void validatesAccountAndBranchFormats() {
        assertDoesNotThrow(() -> AccountValidator.validateAccountNumber("10681-2"));
        assertDoesNotThrow(() -> AccountValidator.validateBranchCode("1234"));
        assertThrows(DomainException.class, () -> AccountValidator.validateAccountNumber(null));
        assertThrows(DomainException.class, () -> AccountValidator.validateAccountNumber(""));
        assertThrows(DomainException.class, () -> AccountValidator.validateAccountNumber("1234-56"));
        assertThrows(DomainException.class, () -> AccountValidator.validateBranchCode(null));
        assertThrows(DomainException.class, () -> AccountValidator.validateBranchCode(""));
        assertThrows(DomainException.class, () -> AccountValidator.validateBranchCode("12ab"));
    }

    @Test
    void validatesCustomerAndAccountType() {
        assertDoesNotThrow(() -> AccountValidator.validateCustomerId(UUID.randomUUID()));
        assertDoesNotThrow(() -> AccountValidator.validateAccountType(AccountType.CHECKING));
        assertThrows(DomainException.class, () -> AccountValidator.validateCustomerId(null));
        assertThrows(DomainException.class, () -> AccountValidator.validateAccountType(null));
    }
}
