package com.event.ticket.booking.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private JwtService service;
    @BeforeEach void setup() {
        service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        ReflectionTestUtils.setField(service, "jwtExpiration", 60_000L);
    }
    @Test void generatesTokenAndExtractsEmail() { String token = service.generateToken("user@example.com"); assertEquals("user@example.com", service.extractEmail(token)); }
    @Test void validatesTokenForMatchingEmail() { String token = service.generateToken("user@example.com"); assertTrue(service.isTokenValid(token, "user@example.com")); }
    @Test void rejectsTokenForDifferentEmail() { String token = service.generateToken("user@example.com"); assertFalse(service.isTokenValid(token, "other@example.com")); }
    @Test void rejectsMalformedToken() { assertThrows(RuntimeException.class, () -> service.extractEmail("not-a-jwt")); }
}
