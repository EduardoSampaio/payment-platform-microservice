package com.payment.platform.customer.infrastructure.adapter.in.rest;

import com.payment.platform.customer.application.dto.CustomerDTO;
import com.payment.platform.customer.application.port.in.BlockCustomerUseCasePort;
import com.payment.platform.customer.application.port.in.CreateCustomerUseCasePort;
import com.payment.platform.customer.application.port.in.GetDetailsCustomerUseCasePort;
import com.payment.platform.customer.application.port.in.UnblockCustomerUseCasePort;
import com.payment.platform.customer.application.port.in.UpdateCustomerUseCasePort;
import com.payment.platform.customer.domain.exception.CustomerNotFoundException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.sql.SQLException;
import java.util.UUID;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

class CustomerControllerTest {

    private static final String BASE_URL = "/api/v1/customers";
    private static final UUID CUSTOMER_ID = UUID.fromString("6382caf7-ef5e-46f2-a2df-771a5c51f6a0");
    private static final String CUSTOMER_JSON = """
            {
              "firstName": "Ana",
              "lastName": "Silva",
              "email": "ana@example.com",
              "document": "529.982.247-25",
              "customerType": "PF",
              "street": "Rua Um",
              "number": "100",
              "complement": "Apto 1",
              "neighborhood": "Centro",
              "city": "Recife",
              "state": "PE",
              "zipCode": "50000-001"
            }
            """;

    private CreateCustomerUseCasePort createCustomerUseCase;
    private GetDetailsCustomerUseCasePort getDetailsCustomerUseCase;
    private UpdateCustomerUseCasePort updateCustomerUseCase;
    private BlockCustomerUseCasePort blockCustomerUseCase;
    private UnblockCustomerUseCasePort unblockCustomerUseCase;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        createCustomerUseCase = mock(CreateCustomerUseCasePort.class);
        getDetailsCustomerUseCase = mock(GetDetailsCustomerUseCasePort.class);
        updateCustomerUseCase = mock(UpdateCustomerUseCasePort.class);
        blockCustomerUseCase = mock(BlockCustomerUseCasePort.class);
        unblockCustomerUseCase = mock(UnblockCustomerUseCasePort.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        CustomerController controller = new CustomerController(
                createCustomerUseCase,
                getDetailsCustomerUseCase,
                updateCustomerUseCase,
                blockCustomerUseCase,
                unblockCustomerUseCase
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new CustomerExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createsCustomerAndReturnsCreatedLocation() throws Exception {
        when(createCustomerUseCase.createCustomer(org.mockito.ArgumentMatchers.any(CustomerDTO.class)))
                .thenReturn(CUSTOMER_ID);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", BASE_URL + "/" + CUSTOMER_ID))
                .andExpect(jsonPath("$").value(CUSTOMER_ID.toString()));

        verify(createCustomerUseCase).createCustomer(org.mockito.ArgumentMatchers.any(CustomerDTO.class));
    }

    @Test
    void rejectsInvalidCreateRequest() throws Exception {
        String invalidRequest = CUSTOMER_JSON
                .replace("\"firstName\": \"Ana\"", "\"firstName\": \" \"")
                .replace("\"lastName\": \"Silva\"", "\"lastName\": \" \"");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.lastName").exists());
    }

    @Test
    void returnsCustomerDetails() throws Exception {
        when(getDetailsCustomerUseCase.getCustomerDetails(CUSTOMER_ID)).thenReturn(customerDTO());

        mockMvc.perform(get(BASE_URL + "/" + CUSTOMER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ana"))
                .andExpect(jsonPath("$.customerType").value("PF"));

        verify(getDetailsCustomerUseCase).getCustomerDetails(CUSTOMER_ID);
    }

    @Test
    void returnsNotFoundWhenCustomerDoesNotExist() throws Exception {
        when(getDetailsCustomerUseCase.getCustomerDetails(CUSTOMER_ID))
                .thenThrow(new CustomerNotFoundException("Customer not found: " + CUSTOMER_ID));

        mockMvc.perform(get(BASE_URL + "/" + CUSTOMER_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer not found: " + CUSTOMER_ID));
    }

    @Test
    void updatesCustomer() throws Exception {
        mockMvc.perform(put(BASE_URL + "/" + CUSTOMER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_JSON))
                .andExpect(status().isNoContent());

        verify(updateCustomerUseCase).updateCustomer(
                org.mockito.ArgumentMatchers.eq(CUSTOMER_ID),
                org.mockito.ArgumentMatchers.any(CustomerDTO.class)
        );
    }

    @Test
    void blocksCustomer() throws Exception {
        mockMvc.perform(patch(BASE_URL + "/" + CUSTOMER_ID + "/block"))
                .andExpect(status().isNoContent());

        verify(blockCustomerUseCase).blockCustomer(CUSTOMER_ID);
    }

    @Test
    void unblocksCustomer() throws Exception {
        mockMvc.perform(patch(BASE_URL + "/" + CUSTOMER_ID + "/unblock"))
                .andExpect(status().isNoContent());

        verify(unblockCustomerUseCase).unblockCustomer(CUSTOMER_ID);
    }

    @Test
    void returnsBadRequestForInvalidDomainData() throws Exception {
        doThrow(new IllegalArgumentException("Unknown customer type: XX"))
                .when(createCustomerUseCase)
                .createCustomer(org.mockito.ArgumentMatchers.any(CustomerDTO.class));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_JSON.replace("\"customerType\": \"PF\"", "\"customerType\": \"XX\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid request"))
                .andExpect(jsonPath("$.errors.general").value("Unknown customer type: XX"));
    }

    @Test
    void returnsConflictWithFieldForDuplicateEmail() throws Exception {
        ConstraintViolationException cause = new ConstraintViolationException(
                "duplicate key",
                new SQLException("duplicate key value violates unique constraint: Key (email)=(ana@example.com)"),
                "UK_OLD_GENERATED_NAME");
        doThrow(new DataIntegrityViolationException("constraint violation", cause))
                .when(createCustomerUseCase)
                .createCustomer(org.mockito.ArgumentMatchers.any(CustomerDTO.class));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Data integrity constraint violated"))
                .andExpect(jsonPath("$.errors.email").value("A customer with this email already exists"));
    }

    @Test
    void returnsConflictWithFieldForDuplicateDocument() throws Exception {
        ConstraintViolationException cause = new ConstraintViolationException(
                "duplicate key", new SQLException("duplicate key"), "uk_customers_document");
        doThrow(new DataIntegrityViolationException("constraint violation", cause))
                .when(createCustomerUseCase)
                .createCustomer(org.mockito.ArgumentMatchers.any(CustomerDTO.class));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Data integrity constraint violated"))
                .andExpect(jsonPath("$.errors.document").value("A customer with this document already exists"));
    }

    @Test
    void returnsGenericConflictWhenConstraintIsUnknown() throws Exception {
        doThrow(new DataIntegrityViolationException("constraint violation"))
                .when(createCustomerUseCase)
                .createCustomer(org.mockito.ArgumentMatchers.any(CustomerDTO.class));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CUSTOMER_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Data integrity constraint violated"))
                .andExpect(jsonPath("$.errors.general").value("Customer data conflicts with an existing record"));
    }

    private CustomerDTO customerDTO() {
        return new CustomerDTO(
                "Ana", "Silva", "ana@example.com", "52998224725", "PF",
                "Rua Um", "100", "Apto 1", "Centro", "Recife", "PE", "50000-001"
        );
    }
}
