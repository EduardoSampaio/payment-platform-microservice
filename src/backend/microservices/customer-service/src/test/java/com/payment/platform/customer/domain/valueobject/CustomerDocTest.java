package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import com.payment.platform.customer.domain.types.CustomerType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerDocTest {

    @Test
    void createsFormattedCpfDocument() {
        CustomerDoc document = new CustomerDoc("529.982.247-25", CustomerType.PF);
        assertEquals("52998224725", document.document());
        assertEquals(CustomerType.PF, document.customerType());
    }

    @Test
    void createsFormattedCnpjDocument() {
        CustomerDoc document = new CustomerDoc("11.222.333/0001-81", CustomerType.PJ);
        assertEquals("11222333000181", document.document());
        assertEquals(CustomerType.PJ, document.customerType());
    }

    @Test
    void rejectsNullDocument() {
        assertThrows(NullPointerException.class, () -> new CustomerDoc(null, CustomerType.PF));
    }

    @Test
    void rejectsNullCustomerType() {
        assertThrows(NullPointerException.class, () -> new CustomerDoc("52998224725", null));
    }

    @Test
    void rejectsInvalidCpf() {
        assertThrows(DomainException.class, () -> new CustomerDoc("11111111111", CustomerType.PF));
    }

    @Test
    void rejectsInvalidCnpj() {
        assertThrows(DomainException.class, () -> new CustomerDoc("11111111111111", CustomerType.PJ));
    }
}
