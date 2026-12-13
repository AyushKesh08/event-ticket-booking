package com.event.ticket.booking.controllers;

import com.event.ticket.booking.dtos.BookingResponse;
import com.event.ticket.booking.entities.UserEntity;
import com.event.ticket.booking.repos.UserRepo;
import com.event.ticket.booking.services.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import com.event.ticket.booking.security.JwtAuthenticationFilter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import com.event.ticket.booking.enums.BookingStatus;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(BookingController.class)
class BookingControllerTest {
    @MockitoBean JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired MockMvc mvc;
    @MockitoBean BookingService bookingService;
    @MockitoBean UserRepo userRepo;
    @Test void bookingEndpointReturnsCreated() throws Exception {
        UserEntity user = new UserEntity(); user.setId(4L); user.setEmail("user@example.com"); when(userRepo.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(bookingService.bookTickets(eq(4L), any())).thenReturn(new BookingResponse(1L, 2L, "Show", 2, new BigDecimal("200.00"), LocalDateTime.now(), BookingStatus.CONFIRMED));
        mvc.perform(post("/api/events/2/book").principal(new UsernamePasswordAuthenticationToken("user@example.com", "password")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"tickets\":2}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.ticketCount").value(2));
    }
    @Test void invalidTicketCountReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/events/2/book").principal(new UsernamePasswordAuthenticationToken("user@example.com", "password")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"tickets\":0}"))
            .andExpect(status().isBadRequest());
    }
}
