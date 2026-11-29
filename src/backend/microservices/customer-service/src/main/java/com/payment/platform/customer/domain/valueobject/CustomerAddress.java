package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;


@Embeddable
public record CustomerAddress(
        @Column(name = "street", nullable = false, length = 100)
        String street,
        @Column(name = "number", nullable = false, length = 10)
        String number,
        @Column(name = "complement",nullable = true, length = 100)
        String complement,
        @Column(name = "neighborhood", nullable = false, length = 100)
        String neighborhood,
        @Column(name = "city", nullable = false, length = 100)
        String city,
        @Column(name = "state", nullable = false, length = 100)
        String state,
        @Column(name = "zip_code", nullable = false, length = 10)
        String zipCode) {

    public CustomerAddress {
        if (street == null || street.isBlank()) {
            throw new DomainException("Street is required");
        }
        if (number == null || number.isBlank()) {
            throw new DomainException("Number is required");
        }
        if (neighborhood == null || neighborhood.isBlank()) {
            throw new DomainException("Neighborhood is required");
        }
        if (city == null || city.isBlank()) {
            throw new DomainException("City is required");
        }
        if (state == null || state.isBlank()) {
            throw new DomainException("State is required");}
        if (zipCode == null || zipCode.isBlank()) {
            throw new DomainException("Zip code is required");
        }
    }
}
