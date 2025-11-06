package in.sp.main.security;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import in.sp.main.model.Role;
import in.sp.main.model.User;
import in.sp.main.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomUserDetailsServiceTest {

    @Test
    void loadUserByUsername_success() {
        UserRepository userRepository = mock(UserRepository.class);
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword("pass");
        user.setRole(Role.USER);

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));

        CustomUserDetailsService service = new CustomUserDetailsService();
        ReflectionTestUtils.setField(service, "userRepository", userRepository);

        UserDetails userDetails = service.loadUserByUsername("john@example.com");
        assertNotNull(userDetails);
        assertEquals("john@example.com", userDetails.getUsername());
        assertEquals("pass", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("USER")));
    }

    @Test
    void loadUserByUsername_notFound() {
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        CustomUserDetailsService service = new CustomUserDetailsService();
        ReflectionTestUtils.setField(service, "userRepository", userRepository);

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("notfound@example.com"));
    }
}