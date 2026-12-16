package com.appointmentbooking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.appointmentbooking.dto.AuthResponse;
import com.appointmentbooking.dto.LoginRequest;
import com.appointmentbooking.dto.RegisterRequest;
import com.appointmentbooking.entity.Role;
import com.appointmentbooking.entity.User;
import com.appointmentbooking.exception.ApiException;
import com.appointmentbooking.repository.RoleRepository;
import com.appointmentbooking.repository.UserRepository;
import com.appointmentbooking.security.JwtService;
import com.appointmentbooking.security.UserPrincipal;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
            userRepository,
            roleRepository,
            passwordEncoder,
            authenticationManager,
            jwtService,
            Duration.ofHours(1)
        );
    }

    @Test
    void registerCreatesCustomerWithEncodedPassword() {
        when(userRepository.existsByEmailIgnoreCase("person@example.com")).thenReturn(false);
        when(roleRepository.findByName("CUSTOMER")).thenReturn(Optional.of(new Role("CUSTOMER")));
        when(passwordEncoder.encode("SecurePass1")).thenReturn("encoded-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(UserPrincipal.class))).thenReturn("token");

        AuthResponse response = authService.register(
            new RegisterRequest("Sample Person", " Person@Example.com ", "SecurePass1")
        );

        assertEquals("token", response.token());
        assertEquals("person@example.com", response.user().email());
        assertEquals("CUSTOMER", response.user().roles().getFirst());
        verify(passwordEncoder).encode("SecurePass1");
    }

    @Test
    void registerRejectsAnExistingEmail() {
        when(userRepository.existsByEmailIgnoreCase("person@example.com")).thenReturn(true);

        ApiException exception = assertThrows(
            ApiException.class,
            () -> authService.register(
                new RegisterRequest("Sample Person", "person@example.com", "SecurePass1")
            )
        );

        assertEquals(409, exception.getStatus().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginAuthenticatesCredentialsAndReturnsToken() {
        User user = new User("Sample Person", "person@example.com", "encoded-hash");
        user.getRoles().add(new Role("CUSTOMER"));
        UserPrincipal principal = new UserPrincipal(user);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(jwtService.generateToken(principal)).thenReturn("token");

        AuthResponse response = authService.login(new LoginRequest("person@example.com", "SecurePass1"));

        assertEquals("token", response.token());
        assertEquals("Bearer", response.tokenType());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
