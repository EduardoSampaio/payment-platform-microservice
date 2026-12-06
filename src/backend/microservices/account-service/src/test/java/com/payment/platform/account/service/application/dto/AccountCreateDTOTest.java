package com.payment.platform.account.service.application.dto;

import com.payment.platform.account.service.application.validation.AccountValidationGroups;
import com.payment.platform.account.service.domain.entity.AccountType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountCreateDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void groupedCreateValidationAcceptsCorrectInputAndRejectsInvalidFields() {
        AccountCreateDTO valid = new AccountCreateDTO("10681-2", "1234", UUID.randomUUID(), AccountType.CHECKING);
        assertTrue(validator.validate(valid, AccountValidationGroups.Create.class).isEmpty());

        AccountCreateDTO invalid = new AccountCreateDTO("106812", "12", null, null);
        var violations = validator.validate(invalid, AccountValidationGroups.Create.class);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("accountNumber")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("branchCode")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("customerId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("accountType")));
    }
}
