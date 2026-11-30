package com.payment.platform.customer.domain.entity;

import com.payment.platform.customer.domain.valueobject.CustomerAddress;
import com.payment.platform.customer.domain.valueobject.CustomerDoc;
import com.payment.platform.customer.domain.valueobject.CustomerName;
import com.payment.platform.customer.domain.valueobject.Email;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "customers", uniqueConstraints = {
        @UniqueConstraint(name = "uk_customers_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_customers_document", columnNames = "document")
})
public class Customer {
    @Getter
    @Id
    private UUID id;
    @Getter
    @Embedded
    private CustomerName name;
    @Getter
    @Column(name = "is_blocked", nullable = false)
    private boolean isBlocked;
    @Getter
    @Embedded
    private Email email;
    @Getter
    @Embedded
    private CustomerDoc document;
    @Getter
    @Embedded
    private CustomerAddress customerAddress;

    protected Customer() {}

    private Customer(UUID id, CustomerName name, Email email, CustomerDoc document, CustomerAddress customerAddress) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.document = document;
        this.customerAddress = customerAddress;
        this.isBlocked = false;
    }

    public static Customer createNewCustomer(CustomerName name, Email email, CustomerDoc document, CustomerAddress customerAddress) {
        return new Customer(UUID.randomUUID(), name, email, document, customerAddress);
    }

    public void changeAddress(CustomerAddress newCustomerAddress) {
        this.customerAddress = newCustomerAddress;
    }

    public void changeEmail(String email) {
        this.email = new Email(email);
    }

    public void changeDocument(CustomerDoc document) {
        this.document = document;
    }

    public void changeName(String firstName, String lastName) {
        this.name = new CustomerName(firstName, lastName);
    }

    public void block() {
        this.isBlocked = true;
    }

    public void unblock() {
        this.isBlocked = false;
    }
}
