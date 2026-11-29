package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.application.port.in.CreateCustomerUseCasePort;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateCustomerUseCase implements CreateCustomerUseCasePort {

    private final CustomerRepository customerRepository;

    public CreateCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public UUID createCustomer(CustomerDTO customerDTO) {
        return customerRepository.create(CustomerUseCaseSupport.createCustomer(customerDTO)).getId();
    }
}
