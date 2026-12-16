package com.appointmentbooking.dto;

import java.time.Instant;

public record CustomerResponse(Long id, String fullName, String email, Instant createdAt, boolean enabled) {
}
