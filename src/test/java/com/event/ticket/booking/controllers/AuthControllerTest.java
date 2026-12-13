package com.event.ticket.booking.controllers;

import com.event.ticket.booking.dtos.AuthResponse;
import com.event.ticket.booking.dtos.RegisterRequest;
import com.event.ticket.booking.dtos.LoginRequest;
import com.event.ticket.booking.services.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.event.ticket.booking.security.JwtAuthenticationFilter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(AuthController.class)
class AuthControllerTest {
    @MockitoBean JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired MockMvc mvc;
    @MockitoBean AuthService authService;
    @Test void registerReturnsCreatedAndToken() throws Exception {
        when(authService.register(any(RegisterRequest.class))).thenReturn(new AuthResponse("jwt-token", "Registration successful"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
            {"name":"Test User","email":"test@example.com","password":"secret123"}
            """))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.token").value("jwt-token"));
    }
    @Test void loginReturnsOkAndToken() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(new AuthResponse("jwt-token", "Login successful"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
            {"email":"test@example.com","password":"secret123"}
            """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").value("jwt-token"));
    }
    @Test void invalidRegistrationReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }
}
