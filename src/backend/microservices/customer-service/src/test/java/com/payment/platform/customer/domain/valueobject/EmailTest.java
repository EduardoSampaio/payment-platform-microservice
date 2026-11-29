package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmailTest {

    @Test
    void acceptsValidEmailAndTrimsIt() {
        Email email = new Email("  user.name+tag@example.com  ");

        assertEquals("user.name+tag@example.com", email.email());
        assertEquals("user.name+tag@example.com", email.getEmail());
    }

    @Test
    void rejectsNullEmail() {
        DomainException exception = assertThrows(DomainException.class, () -> new Email(null));
        assertEquals("Email is required", exception.getMessage());
    }

    @Test
    void rejectsBlankEmail() {
        DomainException exception = assertThrows(DomainException.class, () -> new Email("   "));
        assertEquals("Email is required", exception.getMessage());
    }

    @Test
    void rejectsInvalidFormat() {
        DomainException exception = assertThrows(DomainException.class, () -> new Email("invalid-email"));
        assertEquals("Invalid email format", exception.getMessage());
    }
}
