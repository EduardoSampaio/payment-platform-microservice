package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.application.port.in.GetDetailsCustomerUseCasePort;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetDetailsCustomerUseCase implements GetDetailsCustomerUseCasePort {

    private final CustomerRepository customerRepository;

    public GetDetailsCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerDTO getCustomerDetails(UUID customerId) {
        return CustomerUseCaseSupport.toDTO(
                CustomerUseCaseSupport.requireCustomer(customerRepository, customerId)
        );
    }
}
