package com.payment.platform.customer.domain.validators;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfValidatorTest {

    @Test
    void acceptsValidCpfWithFormatting() {
        assertTrue(CpfValidator.isValid("529.982.247-25"));
    }

    @Test
    void rejectsNullBlankWrongLengthAndRepeatedDigits() {
        assertFalse(CpfValidator.isValid(null));
        assertFalse(CpfValidator.isValid(" "));
        assertFalse(CpfValidator.isValid("123"));
        assertFalse(CpfValidator.isValid("11111111111"));
    }

    @Test
    void rejectsInvalidCheckDigits() {
        assertFalse(CpfValidator.isValid("52998224724"));
    }
}
