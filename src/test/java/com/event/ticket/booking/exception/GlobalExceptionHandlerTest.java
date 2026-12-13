package com.event.ticket.booking.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    @Test void mapsRuntimeExceptionToBadRequest() {
        var response = handler.handleRuntimeException(new RuntimeException("Event not found"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Event not found", response.getBody().get("message"));
    }
    @Test void hidesUnexpectedExceptionDetails() {
        var response = handler.handleGeneralException(new Exception("internal detail"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Something went wrong", response.getBody().get("message"));
    }
}
