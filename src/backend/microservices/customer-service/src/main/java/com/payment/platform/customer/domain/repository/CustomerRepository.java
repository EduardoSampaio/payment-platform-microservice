package com.payment.platform.customer.domain.repository;

import com.payment.platform.customer.domain.entity.Customer;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {
    Customer create(Customer customer);
    Optional<Customer> getDetails(UUID id);
    void update(Customer customer);
    void blockCustomer(UUID id);
    void unblockCustomer(UUID id);
}
