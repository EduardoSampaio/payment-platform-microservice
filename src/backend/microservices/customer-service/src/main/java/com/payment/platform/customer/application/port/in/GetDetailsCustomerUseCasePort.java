package com.payment.platform.customer.application.port.in;

import com.payment.platform.customer.application.dto.CustomerDTO;

import java.util.UUID;

public interface GetDetailsCustomerUseCasePort {
    CustomerDTO getCustomerDetails(UUID customerId);
}
