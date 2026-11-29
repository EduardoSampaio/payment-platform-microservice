package com.payment.platform.customer.domain.entity;

import com.payment.platform.customer.domain.types.CustomerType;
import com.payment.platform.customer.domain.valueobject.CustomerAddress;
import com.payment.platform.customer.domain.valueobject.CustomerDoc;
import com.payment.platform.customer.domain.valueobject.CustomerName;
import com.payment.platform.customer.domain.valueobject.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CustomerTest {

    private CustomerName name;
    private Email email;
    private CustomerDoc document;
    private CustomerAddress address;

    @BeforeEach
    void setUp() {
        name = new CustomerName(" Ana ", " Silva ");
        email = new Email("ana@example.com");
        document = new CustomerDoc("529.982.247-25", CustomerType.PF);
        address = validAddress();
    }

    @Test
    void createNewCustomerInitializesAllFields() {
        Customer customer = Customer.createNewCustomer(name, email, document, address);

        assertNotNull(customer.getId());
        assertEquals(name, customer.getName());
        assertEquals(email, customer.getEmail());
        assertEquals(document, customer.getDocument());
        assertEquals(address, customer.getCustomerAddress());
        assertFalse(customer.isBlocked());
    }

    @Test
    void changeAddressReplacesAddress() {
        Customer customer = Customer.createNewCustomer(name, email, document, address);
        CustomerAddress newAddress = new CustomerAddress(
                "Rua Dois", "200", "Apto 2", "Centro", "Recife", "PE", "50000-000");

        customer.changeAddress(newAddress);

        assertEquals(newAddress, customer.getCustomerAddress());
    }

    @Test
    void changeEmailReplacesEmail() {
        Customer customer = Customer.createNewCustomer(name, email, document, address);

        customer.changeEmail("new@example.com");

        assertEquals("new@example.com", customer.getEmail().email());
    }

    @Test
    void changeNameReplacesNameAndTrimsValues() {
        Customer customer = Customer.createNewCustomer(name, email, document, address);

        customer.changeName(" Joao ", " Santos ");

        assertEquals("Joao", customer.getName().firstName());
        assertEquals("Santos", customer.getName().lastName());
        assertEquals("Joao Santos", customer.getName().fullName());
    }

    private CustomerAddress validAddress() {
        return new CustomerAddress(
                "Rua Um", "100", null, "Centro", "Recife", "PE", "50000-001");
    }
}