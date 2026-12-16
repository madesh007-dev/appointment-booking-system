package com.appointmentbooking.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AppointmentRequest(
    @Positive long serviceId,
    @Positive long availabilityId,
    @NotNull LocalDateTime startsAt,
    @Size(max = 1000) String customerNotes
) {
}
