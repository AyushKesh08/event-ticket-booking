package com.event.ticket.booking.security;

import com.event.ticket.booking.entities.UserEntity;
import com.event.ticket.booking.enums.UserRole;
import com.event.ticket.booking.repos.UserRepo;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomUserDetailsServiceTest {
    private final UserRepo repo = mock(UserRepo.class);
    private final CustomUserDetailsService service = new CustomUserDetailsService(repo);
    @Test void loadsUserAndRoleByEmail() {
        UserEntity u = new UserEntity(); u.setEmail("admin@example.com"); u.setPassword("encoded"); u.setRole(UserRole.ADMIN);
        when(repo.findByEmail("admin@example.com")).thenReturn(Optional.of(u));
        var details = service.loadUserByUsername("admin@example.com");
        assertEquals("admin@example.com", details.getUsername()); assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }
    @Test void throwsWhenUserDoesNotExist() {
        when(repo.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("missing@example.com"));
    }
}
