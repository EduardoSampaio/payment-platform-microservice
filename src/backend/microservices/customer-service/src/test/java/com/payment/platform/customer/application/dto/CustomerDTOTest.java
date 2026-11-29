package com.payment.platform.customer.application.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerDTOTest {

    @Test
    void storesAllFieldsRequiredToCreateCustomer() {
        CustomerDTO dto = new CustomerDTO(
                "Ana",
                "Silva",
                "ana@example.com",
                "529.982.247-25",
                "PF",
                "Rua Um",
                "100",
                "Apto 1",
                "Centro",
                "Recife",
                "PE",
                "50000-001"
        );

        assertEquals("Ana", dto.firstName());
        assertEquals("Silva", dto.lastName());
        assertEquals("ana@example.com", dto.email());
        assertEquals("529.982.247-25", dto.document());
        assertEquals("PF", dto.customerType());
        assertEquals("Rua Um", dto.street());
        assertEquals("100", dto.number());
        assertEquals("Apto 1", dto.complement());
        assertEquals("Centro", dto.neighborhood());
        assertEquals("Recife", dto.city());
        assertEquals("PE", dto.state());
        assertEquals("50000-001", dto.zipCode());
    }
}
