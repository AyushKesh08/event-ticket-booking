package com.event.ticket.booking.controllers;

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
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(MyBookingController.class)
class MyBookingControllerTest {
    @MockitoBean JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired MockMvc mvc;
    @MockitoBean BookingService bookingService;
    @MockitoBean UserRepo userRepo;
    @Test void getMyBookingsReturnsOk() throws Exception {
        UserEntity u = new UserEntity(); u.setId(3L); when(userRepo.findByEmail("user@example.com")).thenReturn(Optional.of(u));
        when(bookingService.getMyBookings(3L)).thenReturn(List.of());
        mvc.perform(get("/api/bookings/me").principal(new UsernamePasswordAuthenticationToken("user@example.com", "password"))).andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(bookingService).getMyBookings(3L);
    }
    @Test void cancelBookingReturnsSuccessMessage() throws Exception {
        UserEntity u = new UserEntity(); u.setId(3L); when(userRepo.findByEmail("user@example.com")).thenReturn(Optional.of(u));
        mvc.perform(post("/api/bookings/9/cancel").principal(new UsernamePasswordAuthenticationToken("user@example.com", "password")).with(csrf()))
            .andExpect(status().isOk()).andExpect(content().string("Booking cancelled successfully"));
        verify(bookingService).cancelBooking(9L, 3L);
    }
}
