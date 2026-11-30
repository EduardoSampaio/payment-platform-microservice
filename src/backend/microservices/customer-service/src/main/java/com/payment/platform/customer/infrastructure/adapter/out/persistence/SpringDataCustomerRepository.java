package com.payment.platform.customer.infrastructure.adapter.out.persistence;

import com.payment.platform.customer.domain.entity.Customer;
import com.payment.platform.customer.domain.valueobject.CustomerDoc;
import com.payment.platform.customer.domain.valueobject.Email;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataCustomerRepository extends JpaRepository<Customer, UUID> {

    boolean existsByEmail(Email email);
    boolean existsByDocument(CustomerDoc document);
}
