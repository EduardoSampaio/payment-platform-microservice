package com.payment.platform.account.service.infrastructure.adapter.in.rest;

import com.payment.platform.account.service.application.dto.AccountCreateDTO;
import com.payment.platform.account.service.domain.exceptions.AccountNotFoundException;
import com.payment.platform.account.service.domain.exceptions.DomainException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();

    @Test
    void mapsNotFoundAndDomainConflict() {
        var notFound = handler.handleNotFound(new AccountNotFoundException(UUID.randomUUID()));
        assertEquals(404, notFound.getStatusCode().value());
        assertEquals("Not Found", notFound.getBody().error());

        var conflict = handler.handleConflict(new DomainException("Invalid account transition"));
        assertEquals(409, conflict.getStatusCode().value());
        assertEquals("Invalid account transition", conflict.getBody().message());
    }

    @Test
    void mapsValidationAndInvalidPathValues() throws Exception {
        MethodParameter parameter = new MethodParameter(
                AccountController.class.getMethod("open", AccountCreateDTO.class), 0);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(
                new AccountCreateDTO("", "", null, null), "accountCreateDTO");
        bindingResult.addError(new FieldError("accountCreateDTO", "accountNumber", "must not be blank"));
        var validation = handler.handleValidation(new MethodArgumentNotValidException(parameter, bindingResult));
        assertEquals(400, validation.getStatusCode().value());
        assertEquals("must not be blank", validation.getBody().validationErrors().get("accountNumber"));

        var invalidPath = handler.handleInvalidRequest(
                new MethodArgumentTypeMismatchException("invalid", UUID.class, "accountId", null, null));
        assertEquals(400, invalidPath.getStatusCode().value());
    }
}
