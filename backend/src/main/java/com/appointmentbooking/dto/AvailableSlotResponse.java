package com.appointmentbooking.dto;

import java.time.LocalDateTime;

public record AvailableSlotResponse(
    Long availabilityId,
    LocalDateTime startsAt,
    LocalDateTime endsAt
) {
}
