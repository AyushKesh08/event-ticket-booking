
package com.event.ticket.booking.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class BookingRequestTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldMapTicketsJsonFieldToTicketCount() throws Exception {

        String json = """
                {
                    "tickets": 2
                }
                """;

        BookingRequest request =
                objectMapper.readValue(json, BookingRequest.class);

        assertEquals(2, request.getTicketCount());
    }
}
