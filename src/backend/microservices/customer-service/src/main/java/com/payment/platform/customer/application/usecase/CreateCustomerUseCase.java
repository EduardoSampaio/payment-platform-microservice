package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.application.port.in.CreateCustomerUseCasePort;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateCustomerUseCase implements CreateCustomerUseCasePort {

    private static final Logger logger = LoggerFactory.getLogger(CreateCustomerUseCase.class);

    private final CustomerRepository customerRepository;

    public CreateCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public UUID createCustomer(CustomerDTO customerDTO) {
        UUID customerId = customerRepository.create(CustomerUseCaseSupport.createCustomer(customerDTO)).getId();
        logger.info("Customer created: customerId={}", customerId);
        return customerId;
    }
}
