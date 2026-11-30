package com.payment.platform.customer.infrastructure.adapter.out.persistence;

import com.payment.platform.customer.domain.entity.Customer;
import com.payment.platform.customer.domain.exception.CustomerNotFoundException;
import com.payment.platform.customer.domain.exception.DocumentAlreadyExistException;
import com.payment.platform.customer.domain.exception.EmailAlreadyExistException;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Repository
public class CustomerRepositoryAdapter implements CustomerRepository {

    private final SpringDataCustomerRepository repository;

    @Override
    public Customer create(Customer customer) {
        return repository.saveAndFlush(customer);
    }

    @Override
    public Optional<Customer> getDetails(UUID id) {
        return repository.findById(id);
    }

    @Override
    public void update(Customer customer) {
        repository.save(customer);
    }

    @Override
    public void unblockCustomer(UUID id) {
        repository.findById(id).ifPresent(customer -> { customer.unblock(); repository.saveAndFlush(customer); });
    }

    @Override
    public void blockCustomer(UUID id) {
       repository.findById(id).ifPresent(customer -> { customer.block(); repository.saveAndFlush(customer); });
    }
}
