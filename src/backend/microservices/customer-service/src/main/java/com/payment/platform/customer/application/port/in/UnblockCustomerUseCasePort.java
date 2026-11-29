package com.payment.platform.customer.application.port.in;

import java.util.UUID;

public interface UnblockCustomerUseCasePort {
    void unblockCustomer(UUID customerId);
}
