package com.payment.platform.customer.application.dto;

import jakarta.validation.constraints.NotBlank;

public record CustomerDTO(
        @NotBlank
        String firstName,
        @NotBlank
        String lastName,
        @NotBlank
        String email,
        @NotBlank
        String document,
        @NotBlank
        String customerType,
        @NotBlank
        String street,
        @NotBlank
        String number,
        String complement,
        @NotBlank
        String neighborhood,
        @NotBlank
        String city,
        @NotBlank
        String state,
        @NotBlank
        String zipCode
) {
}
