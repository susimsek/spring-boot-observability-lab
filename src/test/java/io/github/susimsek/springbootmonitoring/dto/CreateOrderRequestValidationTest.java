package io.github.susimsek.springbootmonitoring.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateOrderRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void acceptsValidOrder() {
        CreateOrderRequest request =
                new CreateOrderRequest("observability-demo", 2, new BigDecimal("21.25"));

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsBlankOrMalformedSku() {
        assertTrue(
                validator.validate(new CreateOrderRequest(" ", 1, BigDecimal.ONE)).stream()
                        .anyMatch(error -> error.getPropertyPath().toString().equals("sku")));
        assertTrue(
                validator
                        .validate(new CreateOrderRequest("invalid sku", 1, BigDecimal.ONE))
                        .stream()
                        .anyMatch(error -> error.getPropertyPath().toString().equals("sku")));
    }

    @Test
    void rejectsQuantityBelowOneAndNonPositivePrice() {
        assertTrue(
                validator.validate(new CreateOrderRequest("valid-sku", 0, BigDecimal.ONE)).stream()
                        .anyMatch(error -> error.getPropertyPath().toString().equals("quantity")));
        assertTrue(
                validator.validate(new CreateOrderRequest("valid-sku", 1, BigDecimal.ZERO)).stream()
                        .anyMatch(error -> error.getPropertyPath().toString().equals("unitPrice")));
    }

    @Test
    void rejectsNullUnitPrice() {
        assertTrue(
                validator.validate(new CreateOrderRequest("valid-sku", 1, null)).stream()
                        .anyMatch(error -> error.getPropertyPath().toString().equals("unitPrice")));
    }
}
