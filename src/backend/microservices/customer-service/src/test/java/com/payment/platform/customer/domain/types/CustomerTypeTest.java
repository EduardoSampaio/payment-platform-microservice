package com.payment.platform.customer.domain.types;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTypeTest {

    @Test
    void convertsEnumNameIgnoringCaseAndWhitespace() {
        assertEquals(CustomerType.PF, CustomerType.fromString(" pf "));
        assertEquals(CustomerType.PJ, CustomerType.fromString("PJ"));
    }

    @Test
    void convertsDescriptionIgnoringCase() {
        assertEquals(CustomerType.PF, CustomerType.fromString("pessoa física"));
        assertEquals(CustomerType.PJ, CustomerType.fromString("Pessoa Jurídica"));
    }

    @Test
    void rejectsNullBlankAndUnknownValues() {
        assertThrows(IllegalArgumentException.class, () -> CustomerType.fromString(null));
        assertThrows(IllegalArgumentException.class, () -> CustomerType.fromString(" "));
        assertThrows(IllegalArgumentException.class, () -> CustomerType.fromString("company"));
    }
}
