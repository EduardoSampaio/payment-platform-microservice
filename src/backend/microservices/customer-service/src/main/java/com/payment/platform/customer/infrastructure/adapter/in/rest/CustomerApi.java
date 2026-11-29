package com.payment.platform.customer.infrastructure.adapter.in.rest;

import com.payment.platform.customer.application.dto.CustomerDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Tag(name = "Customers", description = "Customer management API")
@RequestMapping("/api/v1/customers")
public interface CustomerApi {

    @Operation(summary = "Create a customer")
    @PostMapping
    ResponseEntity<UUID> createCustomer(@Valid @RequestBody CustomerDTO customerDTO);

    @Operation(summary = "Get customer details")
    @GetMapping("/{customerId}")
    ResponseEntity<CustomerDTO> getCustomerDetails(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId
    );

    @Operation(summary = "Update a customer")
    @PutMapping("/{customerId}")
    ResponseEntity<Void> updateCustomer(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId,
            @Valid @RequestBody CustomerDTO customerDTO
    );

    @Operation(summary = "Block a customer")
    @PatchMapping("/{customerId}/block")
    ResponseEntity<Void> blockCustomer(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId
    );

    @Operation(summary = "Unblock a customer")
    @PatchMapping("/{customerId}/unblock")
    ResponseEntity<Void> unblockCustomer(
            @Parameter(description = "Customer ID") @PathVariable UUID customerId
    );
}
