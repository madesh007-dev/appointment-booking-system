package com.appointmentbooking.dto;

import java.util.List;

public record AuthResponse(
    String token,
    String tokenType,
    long expiresInSeconds,
    UserResponse user
) {
    public record UserResponse(Long id, String fullName, String email, List<String> roles) {
    }
}
