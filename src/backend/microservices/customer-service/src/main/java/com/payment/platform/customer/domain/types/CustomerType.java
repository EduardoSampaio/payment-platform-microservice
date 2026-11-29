package com.payment.platform.customer.domain.types;

import lombok.Getter;

@Getter
public enum CustomerType {
    PF("Pessoa Física"),
    PJ("Pessoa Jurídica");

    private final String description;

    CustomerType(String description) {
        this.description = description;
    }

    public static CustomerType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Customer type is required");
        }

        String normalizedValue = value.trim();
        for (CustomerType customerType : values()) {
            if (customerType.name().equalsIgnoreCase(normalizedValue)
                    || customerType.description.equalsIgnoreCase(normalizedValue)) {
                return customerType;
            }
        }

        throw new IllegalArgumentException("Unknown customer type: " + value);
    }
}
