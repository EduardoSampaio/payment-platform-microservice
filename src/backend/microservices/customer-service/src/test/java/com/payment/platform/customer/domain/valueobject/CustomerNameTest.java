package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerNameTest {

    @Test
    void acceptsNameTrimsValuesAndReturnsFullName() {
        CustomerName name = new CustomerName(" Ana ", " Silva ");

        assertEquals("Ana", name.firstName());
        assertEquals("Silva", name.lastName());
        assertEquals("Ana Silva", name.fullName());
    }

    @Test
    void rejectsNullOrBlankFirstName() {
        assertThrows(DomainException.class, () -> new CustomerName(null, "Silva"));
        assertThrows(DomainException.class, () -> new CustomerName(" ", "Silva"));
    }

    @Test
    void rejectsNullOrBlankLastName() {
        assertThrows(DomainException.class, () -> new CustomerName("Ana", null));
        assertThrows(DomainException.class, () -> new CustomerName("Ana", " "));
    }
}
