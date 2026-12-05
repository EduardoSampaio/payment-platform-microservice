package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.application.port.in.GetDetailsCustomerUseCasePort;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetDetailsCustomerUseCase implements GetDetailsCustomerUseCasePort {

    private static final Logger logger = LoggerFactory.getLogger(GetDetailsCustomerUseCase.class);

    private final CustomerRepository customerRepository;

    public GetDetailsCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerDTO getCustomerDetails(UUID customerId) {
        CustomerDTO customer = CustomerUseCaseSupport.toDTO(
                CustomerUseCaseSupport.requireCustomer(customerRepository, customerId));
        logger.debug("Customer details retrieved: customerId={}", customerId);
        return customer;
    }
}
