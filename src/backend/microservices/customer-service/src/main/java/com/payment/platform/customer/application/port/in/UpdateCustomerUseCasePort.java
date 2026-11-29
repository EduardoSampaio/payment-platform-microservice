package com.payment.platform.customer.application.port.in;

import com.payment.platform.customer.application.dto.CustomerDTO;

import java.util.UUID;

public interface UpdateCustomerUseCasePort {
    void updateCustomer(UUID customerId, CustomerDTO customerDTO);
}
