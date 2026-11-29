package com.payment.platform.customer.domain.validators;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CnpjValidatorTest {

    @Test
    void acceptsValidCnpjWithFormatting() {
        assertTrue(CnpjValidator.isValid("11.222.333/0001-81"));
    }

    @Test
    void rejectsNullBlankWrongFormatAndRepeatedCharacters() {
        assertFalse(CnpjValidator.isValid(null));
        assertFalse(CnpjValidator.isValid(" "));
        assertFalse(CnpjValidator.isValid("112223330001"));
        assertFalse(CnpjValidator.isValid("11111111111111"));
        assertFalse(CnpjValidator.isValid("11.222.333/0001-AA"));
    }

    @Test
    void rejectsInvalidCheckDigits() {
        assertFalse(CnpjValidator.isValid("11.222.333/0001-80"));
    }
}
