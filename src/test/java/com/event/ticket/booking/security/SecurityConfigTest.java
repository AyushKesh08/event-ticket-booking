
package com.event.ticket.booking.security;

import com.event.ticket.booking.configs.SecurityConfig;
import com.event.ticket.booking.controllers.EventController;
import com.event.ticket.booking.controllers.BookingController;
import com.event.ticket.booking.dtos.EventRequest;
import com.event.ticket.booking.entities.EventEntity;
import com.event.ticket.booking.services.EventService;
import com.event.ticket.booking.services.BookingService;
import com.event.ticket.booking.repos.UserRepo;
import com.event.ticket.booking.security.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        EventController.class,
        BookingController.class
})

@Import({
    SecurityConfig.class,
    JwtAuthenticationFilter.class
})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private UserRepo userRepo;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    // 1. Unauthenticated user cannot view personal bookings
    @Test
    void shouldRejectUnauthenticatedUserFromViewingBookings()
            throws Exception {

        mockMvc.perform(get("/api/bookings/me"))
        .andExpect(status().isForbidden());
    }

    // 2. Anyone can view upcoming events
    @Test
    void shouldAllowPublicEventListing() throws Exception {

        when(eventService.getUpcomingEvents())
                .thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk());
    }

    // 3. Normal USER cannot create an event
    @Test
    @WithMockUser(roles = "USER")
    void shouldRejectUserFromCreatingEvent() throws Exception {

        mockMvc.perform(post("/api/events"))
                .andExpect(status().isForbidden());
    }

    // 4. ADMIN can create an event
    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminToCreateEvent() throws Exception {

        when(eventService.createEvent(any(EventRequest.class)))
                .thenReturn(new EventEntity());

        String requestBody = """
                {
                    "eventCode": "TEST001",
                    "name": "Test Concert",
                    "venue": "Jabalpur",
                    "category": "CONCERT",
                    "dateTime": "2099-12-25T18:00:00",
                    "ticketPrice": 500,
                    "availableSeats": 100
                }
                """;

        mockMvc.perform(post("/api/events")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isCreated());
    }

    // 5. Normal USER cannot add seats
    @Test
    @WithMockUser(roles = "USER")
    void shouldRejectUserFromAddingSeats() throws Exception {

        mockMvc.perform(post("/api/events/1/add-seats"))
                .andExpect(status().isForbidden());
    }

    // 6. Authenticated USER can access the booking route
    @Test
    @WithMockUser(roles = "USER")
    void shouldAllowAuthenticatedUserToAccessBookingRoute()
            throws Exception {

        mockMvc.perform(post("/api/events/1/book"))
                .andExpect(status().isBadRequest());
    }
}
