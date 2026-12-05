package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.domain.entity.Customer;
import com.payment.platform.customer.domain.exception.CustomerNotFoundException;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import com.payment.platform.customer.domain.types.CustomerType;
import com.payment.platform.customer.domain.valueobject.CustomerAddress;
import com.payment.platform.customer.domain.valueobject.CustomerDoc;
import com.payment.platform.customer.domain.valueobject.CustomerName;
import com.payment.platform.customer.domain.valueobject.Email;

import java.util.UUID;

final class CustomerUseCaseSupport {

    private CustomerUseCaseSupport() {
    }

    static Customer createCustomer(CustomerDTO dto) {
        return Customer.createNewCustomer(
                new CustomerName(dto.firstName(), dto.lastName()),
                new Email(dto.email()),
                toDocument(dto),
                toAddress(dto)
        );
    }

    static CustomerDoc toDocument(CustomerDTO dto) {
        return new CustomerDoc(dto.document(), CustomerType.fromString(dto.customerType()));
    }

    static CustomerAddress toAddress(CustomerDTO dto) {
        return new CustomerAddress(
                dto.street(),
                dto.number(),
                dto.complement(),
                dto.neighborhood(),
                dto.city(),
                dto.state(),
                dto.zipCode()
        );
    }

    static Customer requireCustomer(CustomerRepository repository, UUID customerId) {
        return repository.getDetails(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));
    }

    static CustomerDTO toDTO(Customer customer) {
        CustomerName name = customer.getName();
        CustomerDoc document = customer.getDocument();
        CustomerAddress address = customer.getCustomerAddress();

        return new CustomerDTO(
                name.firstName(),
                name.lastName(),
                customer.getEmail().email(),
                document.document(),
                document.customerType().name(),
                address.street(),
                address.number(),
                address.complement(),
                address.neighborhood(),
                address.city(),
                address.state(),
                address.zipCode()
        );
    }
}
