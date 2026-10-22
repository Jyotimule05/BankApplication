
package com.bank.bankapplication.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    // Test 1: Duplicate resource exception
    @Test
    void testHandleDuplicateResource() {

        DuplicateResourceException exception =
                new DuplicateResourceException(
                        "Email already registered"
                );

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleDuplicateResource(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "Email already registered",
                response.getBody().get("message")
        );
    }

    // Test 2: Unauthorized exception
    @Test
    void testHandleUnauthorized() {

        UnauthorizedException exception =
                new UnauthorizedException("Invalid password");

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleUnauthorized(exception);

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                response.getStatusCode()
        );

        assertEquals(
                "Invalid password",
                response.getBody().get("message")
        );
    }


    @Test
    void testHandleValidation() throws NoSuchMethodException {

        // Arrange: Validation error तयार करा
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(
                        new Object(), "registrationRequest");

        bindingResult.addError(
                new FieldError(
                        "registrationRequest",
                        "email",
                        "Invalid email"
                )
        );

        MethodParameter methodParameter =
                new MethodParameter(
                        DummyController.class.getMethod("dummyMethod"),
                        -1
                );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        methodParameter,
                        bindingResult
                );

        // Act: Exception handler call करा
        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleValidation(exception);

        // Assert: Response तपासा
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertEquals(
                "Validation failed",
                response.getBody().get("message")
        );

        @SuppressWarnings("unchecked")
        Map<String, String> errors =
                (Map<String, String>) response.getBody().get("errors");

        assertEquals("Invalid email", errors.get("email"));
    }

    static class DummyController {
        public void dummyMethod() {
        }
    }

}
