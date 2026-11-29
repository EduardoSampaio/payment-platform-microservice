package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.application.port.in.UpdateCustomerUseCasePort;
import com.payment.platform.customer.domain.entity.Customer;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import com.payment.platform.customer.domain.types.CustomerType;
import com.payment.platform.customer.domain.valueobject.CustomerDoc;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdateCustomerUseCase implements UpdateCustomerUseCasePort {

    private final CustomerRepository customerRepository;

    public UpdateCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void updateCustomer(UUID customerId, CustomerDTO customerDTO) {
        Customer customer = CustomerUseCaseSupport.requireCustomer(customerRepository, customerId);
        customer.changeName(customerDTO.firstName(), customerDTO.lastName());
        customer.changeEmail(customerDTO.email());
        customer.changeDocument(new CustomerDoc(
                customerDTO.document(),
                CustomerType.fromString(customerDTO.customerType())
        ));
        customer.changeAddress(CustomerUseCaseSupport.toAddress(customerDTO));
        customerRepository.update(customer);
    }
}
