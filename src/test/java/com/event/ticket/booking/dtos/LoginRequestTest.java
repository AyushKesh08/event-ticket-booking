package com.event.ticket.booking.dtos;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {
    private static Validator validator;
    @BeforeAll static void setup() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }
    @Test void acceptsValidLogin() {
        LoginRequest r = new LoginRequest(); r.setEmail("test@example.com"); r.setPassword("secret");
        assertTrue(validator.validate(r).isEmpty());
    }
    @Test void rejectsMissingCredentials() {
        assertEquals(2, validator.validate(new LoginRequest()).size());
    }
    @Test void rejectsMalformedEmail() {
        LoginRequest r = new LoginRequest(); r.setEmail("wrong"); r.setPassword("secret");
        assertTrue(validator.validate(r).stream().anyMatch(e -> e.getPropertyPath().toString().equals("email")));
    }
}
