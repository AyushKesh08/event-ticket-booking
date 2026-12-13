package com.event.ticket.booking.dtos;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AddSeatsRequestTest {
    private static Validator validator;
    @BeforeAll static void setup() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }
    @Test void acceptsPositiveSeatCount() { AddSeatsRequest r = new AddSeatsRequest(); r.setSeats(5); assertTrue(validator.validate(r).isEmpty()); }
    @Test void rejectsNullSeatCount() { assertFalse(validator.validate(new AddSeatsRequest()).isEmpty()); }
    @Test void rejectsZeroAndNegativeSeatCount() { for (int n : new int[]{0, -1}) { AddSeatsRequest r = new AddSeatsRequest(); r.setSeats(n); assertFalse(validator.validate(r).isEmpty()); } }
}
