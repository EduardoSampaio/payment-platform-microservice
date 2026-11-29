package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Email(
        @Column(name = "email", nullable = false, unique = true, length = 50)
        String email
) {

    public Email {
        if (email == null || email.isBlank()) {
            throw new DomainException("Email is required");
        }

        email = email.trim();

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new DomainException("Invalid email format");
        }
    }

    public String getEmail() {
        return email;
    }
}
