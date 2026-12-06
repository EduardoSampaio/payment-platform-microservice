package com.payment.platform.customer.infrastructure.adapter.in.rest;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.application.port.in.CreateCustomerUseCasePort;
import com.payment.platform.customer.application.port.in.GetDetailsCustomerUseCasePort;
import com.payment.platform.customer.application.port.in.UpdateCustomerUseCasePort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
public class CustomerController implements CustomerApi {

    private final CreateCustomerUseCasePort createCustomerUseCase;
    private final GetDetailsCustomerUseCasePort getDetailsCustomerUseCase;
    private final UpdateCustomerUseCasePort updateCustomerUseCase;

    public CustomerController(
            CreateCustomerUseCasePort createCustomerUseCase,
            GetDetailsCustomerUseCasePort getDetailsCustomerUseCase,
            UpdateCustomerUseCasePort updateCustomerUseCase
    ) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.getDetailsCustomerUseCase = getDetailsCustomerUseCase;
        this.updateCustomerUseCase = updateCustomerUseCase;
    }

    @Override
    public ResponseEntity<UUID> createCustomer(CustomerDTO customerDTO) {
        UUID customerId = createCustomerUseCase.createCustomer(customerDTO);
        return ResponseEntity.created(URI.create(CustomerApi.BASE_PATH + "/" + customerId)).body(customerId);
    }

    @Override
    public ResponseEntity<CustomerDTO> getCustomerDetails(UUID customerId) {
        return ResponseEntity.ok(getDetailsCustomerUseCase.getCustomerDetails(customerId));
    }

    @Override
    public ResponseEntity<Void> updateCustomer(UUID customerId, CustomerDTO customerDTO) {
        updateCustomerUseCase.updateCustomer(customerId, customerDTO);
        return ResponseEntity.noContent().build();
    }

}
