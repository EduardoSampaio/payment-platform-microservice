package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.port.in.UnblockCustomerUseCasePort;
import com.payment.platform.customer.domain.entity.Customer;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UnblockCustomerUseCase implements UnblockCustomerUseCasePort {

    private final CustomerRepository customerRepository;

    public UnblockCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void unblockCustomer(UUID customerId) {
        Customer customer = CustomerUseCaseSupport.requireCustomer(customerRepository, customerId);
        customer.unblock();
        customerRepository.update(customer);
    }
}
