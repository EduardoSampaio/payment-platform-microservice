package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record CustomerName(
        @Column(name = "first_name", nullable = false, length = 30)
        String firstName,
        @Column(name = "last_name", nullable = false, length = 30)
        String lastName
) {

    public CustomerName {
        if (firstName == null || firstName.isBlank()) {
            throw new DomainException("First name is required");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new DomainException("Last name is required");
        }

        firstName = firstName.trim();
        lastName = lastName.trim();
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}