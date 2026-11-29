package com.payment.platform.customer.domain.valueobject;

import com.payment.platform.customer.domain.exception.DomainException;
import com.payment.platform.customer.domain.types.CustomerType;
import com.payment.platform.customer.domain.validators.CnpjValidator;
import com.payment.platform.customer.domain.validators.CpfValidator;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Objects;

@Embeddable
public record CustomerDoc(

        @Column(name = "document", nullable = false, unique = true, length = 14)
        String document,

        @Enumerated(EnumType.STRING)
        @Column(name = "customer_type", nullable = false)
        CustomerType customerType

) {

    public CustomerDoc {
        Objects.requireNonNull(document, "Document is required");
        Objects.requireNonNull(customerType, "Customer type is required");

        document = document.replaceAll("\\D", "");

        switch (customerType) {
            case PF -> {
                if (!CpfValidator.isValid(document)) {
                    throw new DomainException("Invalid CPF");
                }
            }
            case PJ -> {
                if (!CnpjValidator.isValid(document)) {
                    throw new DomainException("Invalid CNPJ");
                }
            }
        }
    }
}