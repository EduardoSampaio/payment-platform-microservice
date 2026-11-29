package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerAddressTest {

    @Test
    void createsAddress() {
        CustomerAddress address = validAddress();

        assertEquals("Rua Um", address.street());
        assertEquals("100", address.number());
        assertEquals("Centro", address.neighborhood());
        assertEquals("Recife", address.city());
        assertEquals("PE", address.state());
        assertEquals("50000-001", address.zipCode());
    }

    @Test
    void rejectsMissingRequiredFields() {
        assertThrows(DomainException.class, () -> new CustomerAddress(null, "100", null, "Centro", "Recife", "PE", "50000-001"));
        assertThrows(DomainException.class, () -> new CustomerAddress("Rua", " ", null, "Centro", "Recife", "PE", "50000-001"));
        assertThrows(DomainException.class, () -> new CustomerAddress("Rua", "100", null, null, "Recife", "PE", "50000-001"));
        assertThrows(DomainException.class, () -> new CustomerAddress("Rua", "100", null, "Centro", " ", "PE", "50000-001"));
        assertThrows(DomainException.class, () -> new CustomerAddress("Rua", "100", null, "Centro", "Recife", null, "50000-001"));
        assertThrows(DomainException.class, () -> new CustomerAddress("Rua", "100", null, "Centro", "Recife", "PE", " "));
    }

    private CustomerAddress validAddress() {
        return new CustomerAddress("Rua Um", "100", "Apto", "Centro", "Recife", "PE", "50000-001");
    }
}
