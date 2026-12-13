package com.event.ticket.booking.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {
    private final JwtService jwtService = mock(JwtService.class);
    private final CustomUserDetailsService userDetailsService = mock(CustomUserDetailsService.class);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userDetailsService);
    @AfterEach void clearContext() { SecurityContextHolder.clearContext(); }
    @Test void continuesWhenAuthorizationHeaderIsMissing() throws Exception {
        var request = new MockHttpServletRequest(); var response = new MockHttpServletResponse(); FilterChain chain = mock(FilterChain.class);
        filter.doFilter(request, response, chain); verify(chain).doFilter(request, response); verifyNoInteractions(jwtService, userDetailsService);
    }
    @Test void continuesWhenBearerTokenIsMalformed() throws Exception {
        var request = new MockHttpServletRequest(); request.addHeader("Authorization", "Bearer broken");
        var response = new MockHttpServletResponse(); FilterChain chain = mock(FilterChain.class);
        when(jwtService.extractEmail("broken")).thenThrow(new IllegalArgumentException("bad token"));
        filter.doFilter(request, response, chain); verify(chain).doFilter(request, response);
    }
}
