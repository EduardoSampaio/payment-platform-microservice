package com.payment.platform.customer.infrastructure.adapter.out.persistence;

import com.payment.platform.customer.domain.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataCustomerRepository extends JpaRepository<Customer, UUID> {
}
