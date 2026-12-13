package com.event.ticket.booking.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.event.ticket.booking.dtos.RegisterRequest;
import com.event.ticket.booking.dtos.LoginRequest;
import com.event.ticket.booking.dtos.AuthResponse;

import com.event.ticket.booking.entities.UserEntity;
import com.event.ticket.booking.enums.UserRole;
import com.event.ticket.booking.repos.UserRepo;
import com.event.ticket.booking.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    // Helper method
    private RegisterRequest createRegisterRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Ayush");
        request.setEmail("ayush@gmail.com");
        request.setPassword("password123");
        return request;
    }

    private LoginRequest createLoginRequest() {
        LoginRequest request = new LoginRequest();
        request.setEmail("ayush@gmail.com");
        request.setPassword("password123");
        return request;
    }

    // 1. Register user successfully
    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = createRegisterRequest();

        when(userRepo.existsByEmail("ayush@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(jwtService.generateToken("ayush@gmail.com"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("test-jwt-token", response.getToken());
        assertEquals("Registration successful", response.getMessage());

        verify(userRepo).save(any(UserEntity.class));
        verify(jwtService).generateToken("ayush@gmail.com");
    }

    // 2. Reject duplicate email
    @Test
    void shouldRejectDuplicateEmail() {

        RegisterRequest request = createRegisterRequest();

        when(userRepo.existsByEmail("ayush@gmail.com"))
                .thenReturn(true);

        assertThrows(RuntimeException.class,
                () -> authService.register(request));

        verify(userRepo, never()).save(any(UserEntity.class));
        verify(jwtService, never()).generateToken(anyString());
    }

    // 3. Password should be encoded
    @Test
    void shouldEncodePasswordBeforeSaving() {

        RegisterRequest request = createRegisterRequest();

        when(userRepo.existsByEmail("ayush@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(jwtService.generateToken("ayush@gmail.com"))
                .thenReturn("test-jwt-token");

        authService.register(request);

        verify(passwordEncoder).encode("password123");

        verify(userRepo).save(argThat(user ->
                "encodedPassword".equals(user.getPassword())
        ));
    }

    // 4. New user should have USER role
    @Test
    void shouldAssignUserRoleOnRegistration() {

        RegisterRequest request = createRegisterRequest();

        when(userRepo.existsByEmail("ayush@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(jwtService.generateToken("ayush@gmail.com"))
                .thenReturn("test-jwt-token");

        authService.register(request);

        verify(userRepo).save(argThat(user ->
                user.getRole() == UserRole.USER
        ));
    }

    // 5. Login successfully
    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = createLoginRequest();

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));

        when(jwtService.generateToken("ayush@gmail.com"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("test-jwt-token", response.getToken());
        assertEquals("Login successful", response.getMessage());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));

        verify(jwtService).generateToken("ayush@gmail.com");
    }

    // 6. Reject invalid login credentials
    @Test
    void shouldRejectLoginWithInvalidCredentials() {

        LoginRequest request = createLoginRequest();

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(request));

        verify(jwtService, never()).generateToken(anyString());
    }

    // 7. Verify login uses correct email and password
    @Test
    void shouldAuthenticateWithCorrectCredentials() {

        LoginRequest request = createLoginRequest();

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));

        when(jwtService.generateToken("ayush@gmail.com"))
                .thenReturn("test-jwt-token");

        authService.login(request);

        verify(authenticationManager).authenticate(argThat(auth ->
                "ayush@gmail.com".equals(auth.getPrincipal())
                && "password123".equals(auth.getCredentials())
        ));
    }

    // 8. Registration should not save user if password encoding fails
    @Test
    void shouldNotSaveUserWhenPasswordEncodingFails() {

        RegisterRequest request = createRegisterRequest();

        when(userRepo.existsByEmail("ayush@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenThrow(new RuntimeException("Encoding failed"));

        assertThrows(RuntimeException.class,
                () -> authService.register(request));

        verify(userRepo, never()).save(any(UserEntity.class));
        verify(jwtService, never()).generateToken(anyString());
    }
}
