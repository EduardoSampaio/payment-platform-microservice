package com.payment.platform.customer.application.port.in;

import java.util.UUID;

public interface BlockCustomerUseCasePort {
    void blockCustomer(UUID customerId);
}
