package com.payment.platform.customer.application.usecase;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.domain.entity.Customer;
import com.payment.platform.customer.domain.exception.DomainException;
import com.payment.platform.customer.domain.repository.CustomerRepository;
import com.payment.platform.customer.domain.types.CustomerType;
import com.payment.platform.customer.domain.valueobject.CustomerAddress;
import com.payment.platform.customer.domain.valueobject.CustomerDoc;
import com.payment.platform.customer.domain.valueobject.CustomerName;
import com.payment.platform.customer.domain.valueobject.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomerUseCaseTest {

    private CustomerRepository repository;
    private CustomerDTO dto;
    private Customer customer;

    @BeforeEach
    void setUp() {
        repository = mock(CustomerRepository.class);
        dto = new CustomerDTO(
                "Ana", "Silva", "ana@example.com", "529.982.247-25", "PF",
                "Rua Um", "100", "Apto 1", "Centro", "Recife", "PE", "50000-001"
        );
        customer = Customer.createNewCustomer(
                new CustomerName("Ana", "Silva"),
                new Email("ana@example.com"),
                new CustomerDoc("529.982.247-25", CustomerType.PF),
                address()
        );
    }

    @Test
    void createsCustomerFromDtoAndReturnsPersistedId() {
        when(repository.create(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UUID id = new CreateCustomerUseCase(repository).createCustomer(dto);

        var captor = forClass(Customer.class);
        verify(repository).create(captor.capture());
        assertEquals(id, captor.getValue().getId());
        assertEquals(dto.firstName(), captor.getValue().getName().firstName());
        assertEquals(dto.email(), captor.getValue().getEmail().email());
    }

    @Test
    void returnsCustomerDetailsAsDto() {
        UUID id = customer.getId();
        when(repository.getDetails(id)).thenReturn(Optional.of(customer));

        CustomerDTO details = new GetDetailsCustomerUseCase(repository).getCustomerDetails(id);

        assertEquals(new CustomerDTO(
                dto.firstName(), dto.lastName(), dto.email(), "52998224725", dto.customerType(),
                dto.street(), dto.number(), dto.complement(), dto.neighborhood(), dto.city(), dto.state(), dto.zipCode()
        ), details);
    }

    @Test
    void failsToGetDetailsForUnknownCustomer() {
        UUID id = UUID.randomUUID();
        when(repository.getDetails(id)).thenReturn(Optional.empty());

        assertThrows(DomainException.class, () -> new GetDetailsCustomerUseCase(repository).getCustomerDetails(id));
    }

    @Test
    void updatesCustomerFields() {
        UUID id = customer.getId();
        CustomerDTO changed = new CustomerDTO(
                "Joao", "Santos", "joao@example.com", "11222333000181", "PJ",
                "Rua Dois", "200", null, "Boa Vista", "Recife", "PE", "50000-002"
        );
        when(repository.getDetails(id)).thenReturn(Optional.of(customer));

        new UpdateCustomerUseCase(repository).updateCustomer(id, changed);

        assertEquals("Joao", customer.getName().firstName());
        assertEquals("Santos", customer.getName().lastName());
        assertEquals("joao@example.com", customer.getEmail().email());
        assertEquals("11222333000181", customer.getDocument().document());
        assertEquals(CustomerType.PJ, customer.getDocument().customerType());
        assertEquals("Rua Dois", customer.getCustomerAddress().street());
        verify(repository).update(customer);
    }

    @Test
    void failsToUpdateUnknownCustomer() {
        UUID id = UUID.randomUUID();
        when(repository.getDetails(id)).thenReturn(Optional.empty());

        assertThrows(DomainException.class, () -> new UpdateCustomerUseCase(repository).updateCustomer(id, dto));
    }

    @Test
    void blocksExistingCustomer() {
        UUID id = customer.getId();
        when(repository.getDetails(id)).thenReturn(Optional.of(customer));

        new BlockCustomerUseCase(repository).blockCustomer(id);

        assertTrue(customer.isBlocked());
        verify(repository).update(customer);
    }

    @Test
    void failsToBlockUnknownCustomer() {
        UUID id = UUID.randomUUID();
        when(repository.getDetails(id)).thenReturn(Optional.empty());

        assertThrows(DomainException.class, () -> new BlockCustomerUseCase(repository).blockCustomer(id));
    }

    @Test
    void unblocksExistingCustomer() {
        UUID id = customer.getId();
        customer.block();
        when(repository.getDetails(id)).thenReturn(Optional.of(customer));

        new UnblockCustomerUseCase(repository).unblockCustomer(id);

        assertFalse(customer.isBlocked());
        verify(repository).update(customer);
    }

    @Test
    void failsToUnblockUnknownCustomer() {
        UUID id = UUID.randomUUID();
        when(repository.getDetails(id)).thenReturn(Optional.empty());

        assertThrows(DomainException.class, () -> new UnblockCustomerUseCase(repository).unblockCustomer(id));
    }

    private CustomerAddress address() {
        return new CustomerAddress("Rua Um", "100", "Apto 1", "Centro", "Recife", "PE", "50000-001");
    }

}
