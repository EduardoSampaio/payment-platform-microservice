package com.payment.platform.customer.infrastructure.adapter.in.rest;

import com.payment.platform.customer.domain.exception.CustomerNotFoundException;
import com.payment.platform.customer.domain.exception.DomainException;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestControllerAdvice
public class CustomerExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomerExceptionHandler.class);
    private static final Pattern POSTGRES_UNIQUE_KEY_FIELD =
            Pattern.compile("(?i)\\bkey\\s*\\(\\s*(email|document)\\s*\\)\\s*=");

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(CustomerNotFoundException exception) {
        logger.warn("Customer not found: {}", exception.getMessage());
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException exception) {
        String field = findViolatedField(exception);
        logger.warn("Customer data integrity conflict: field={}, errorType={}",
                field == null ? "unknown" : field, exception.getClass().getSimpleName());
        Map<String, String> errors = field == null
                ? Map.of("general", "Customer data conflicts with an existing record")
                : Map.of(field, "A customer with this " + field + " already exists");
        return errorResponse(HttpStatus.CONFLICT, "Data integrity constraint violated", errors);
    }

    private String findViolatedField(Throwable exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException violationException) {
                String field = fieldFromIdentifier(violationException.getConstraintName());
                if (field != null) {
                    return field;
                }
            }
            Matcher matcher = POSTGRES_UNIQUE_KEY_FIELD.matcher(
                    cause.getMessage() == null ? "" : cause.getMessage());
            if (matcher.find()) {
                return matcher.group(1).toLowerCase(java.util.Locale.ROOT);
            }
            cause = cause.getCause();
        }
        return null;
    }

    private String fieldFromIdentifier(String identifier) {
        if (identifier == null) {
            return null;
        }
        String normalized = identifier.toLowerCase(java.util.Locale.ROOT);
        if (normalized.contains("email")) {
            return "email";
        }
        if (normalized.contains("document")) {
            return "document";
        }
        return null;
    }

    @ExceptionHandler({DomainException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> handleDomainError(RuntimeException exception) {
        logger.warn("Invalid customer request: errorType={}", exception.getClass().getSimpleName());
        return errorResponse(HttpStatus.BAD_REQUEST, "Invalid request",
                Map.of("general", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(MethodArgumentNotValidException exception) {
        logger.warn("Customer request validation failed: errorCount={}",
                exception.getBindingResult().getErrorCount());
        Map<String, String> errors = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage(),
                        (first, next) -> first + "; " + next,
                        TreeMap::new
                ));
        return errorResponse(HttpStatus.BAD_REQUEST, "Validation failed", errors);
    }

    private ResponseEntity<ErrorResponse> errorResponse(
            HttpStatus status, String message, Map<String, String> errors) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), message, errors));
    }

    public record ErrorResponse(int status, String message, Map<String, String> errors) {
    }
}
