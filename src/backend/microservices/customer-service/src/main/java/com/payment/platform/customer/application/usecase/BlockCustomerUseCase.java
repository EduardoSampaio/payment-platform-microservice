package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.port.in.BlockCustomerUseCasePort;
import com.payment.platform.customer.domain.entity.Customer;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class BlockCustomerUseCase implements BlockCustomerUseCasePort {

    private final CustomerRepository customerRepository;

    public BlockCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void blockCustomer(UUID customerId) {
        Customer customer = CustomerUseCaseSupport.requireCustomer(customerRepository, customerId);
        customer.block();
        customerRepository.update(customer);
    }
}
