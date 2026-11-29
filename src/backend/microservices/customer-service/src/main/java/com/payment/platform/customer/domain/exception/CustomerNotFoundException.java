package com.payment.platform.customer.domain.exception;

public class CustomerNotFoundException extends DomainException {
    public CustomerNotFoundException(String message) {
        super(message);
    }
}
