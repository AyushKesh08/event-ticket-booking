package com.event.ticket.booking.dtos;

import com.event.ticket.booking.enums.EventCategory;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class EventRequestTest {
    private static Validator validator;
    @BeforeAll static void setup() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }
    private EventRequest validRequest() {
        EventRequest r = new EventRequest(); r.setEventCode("EVT-1"); r.setName("Concert"); r.setVenue("Jabalpur");
        r.setCategory(EventCategory.CONCERT); r.setDateTime(LocalDateTime.now().plusDays(2)); r.setTicketPrice(new BigDecimal("100.00")); r.setAvailableSeats(20); return r;
    }
    @Test void acceptsValidEvent() { assertTrue(validator.validate(validRequest()).isEmpty()); }
    @Test void rejectsMissingRequiredFields() { assertFalse(validator.validate(new EventRequest()).isEmpty()); }
    @Test void rejectsPastEventDate() { EventRequest r = validRequest(); r.setDateTime(LocalDateTime.now().minusDays(1)); assertTrue(validator.validate(r).stream().anyMatch(e -> e.getPropertyPath().toString().equals("dateTime"))); }
    @Test void rejectsZeroOrNegativeTicketPrice() { EventRequest r = validRequest(); r.setTicketPrice(BigDecimal.ZERO); assertTrue(validator.validate(r).stream().anyMatch(e -> e.getPropertyPath().toString().equals("ticketPrice"))); }
    @Test void rejectsZeroAvailableSeats() { EventRequest r = validRequest(); r.setAvailableSeats(0); assertTrue(validator.validate(r).stream().anyMatch(e -> e.getPropertyPath().toString().equals("availableSeats"))); }
}
