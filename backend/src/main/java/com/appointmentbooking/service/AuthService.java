package com.appointmentbooking.service;

import java.time.Duration;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long tokenExpirationSeconds;

    public AuthService(
        UserRepository userRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        @Value("${app.jwt.expiration}") Duration tokenExpiration
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.tokenExpirationSeconds = tokenExpiration.toSeconds();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validatePasswordByteLength(request.password());
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        Role customerRole = roleRepository.findByName("CUSTOMER")
            .orElseThrow(() -> new IllegalStateException("CUSTOMER role is missing; apply database/schema.sql"));
        User user = new User(
            request.fullName().trim(),
            email,
            passwordEncoder.encode(request.password())
        );
        user.getRoles().add(customerRole);
        User savedUser = userRepository.save(user);
        return createResponse(new UserPrincipal(savedUser));
    }

    public AuthResponse login(LoginRequest request) {
        validatePasswordByteLength(request.password());
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email().trim(), request.password())
        );
        return createResponse((UserPrincipal) authentication.getPrincipal());
    }

    private AuthResponse createResponse(UserPrincipal user) {
        var roles = user.getAuthorities().stream()
            .map(authority -> authority.getAuthority().substring("ROLE_".length()))
            .sorted(Comparator.naturalOrder())
            .toList();
        return new AuthResponse(
            jwtService.generateToken(user),
            "Bearer",
            tokenExpirationSeconds,
            new AuthResponse.UserResponse(user.getId(), user.getFullName(), user.getUsername(), roles)
        );
    }

    private void validatePasswordByteLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must not exceed 72 UTF-8 bytes");
        }
    }
}
