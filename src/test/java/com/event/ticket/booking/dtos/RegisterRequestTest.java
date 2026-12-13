package com.event.ticket.booking.dtos;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegisterRequestTest {
    private static Validator validator;
    @BeforeAll static void setup() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }
    @Test void acceptsValidRegistration() {
        RegisterRequest r = new RegisterRequest(); r.setName("Test User"); r.setEmail("test@example.com"); r.setPassword("secret123");
        assertTrue(validator.validate(r).isEmpty());
    }
    @Test void rejectsBlankNameEmailAndPassword() {
        RegisterRequest r = new RegisterRequest();
        var errors = validator.validate(r);
        assertEquals(3, errors.size());
    }
    @Test void rejectsInvalidEmail() {
        RegisterRequest r = new RegisterRequest(); r.setName("Test"); r.setEmail("bad-email"); r.setPassword("secret123");
        assertTrue(validator.validate(r).stream().anyMatch(e -> e.getPropertyPath().toString().equals("email")));
    }
    @Test void rejectsPasswordShorterThanSixCharacters() {
        RegisterRequest r = new RegisterRequest(); r.setName("Test"); r.setEmail("test@example.com"); r.setPassword("123");
        assertTrue(validator.validate(r).stream().anyMatch(e -> e.getPropertyPath().toString().equals("password")));
    }
}
