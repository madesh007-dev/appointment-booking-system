package com.appointmentbooking.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record AvailabilityRequest(
    @NotNull LocalDateTime startsAt,
    @NotNull LocalDateTime endsAt
) {
}
