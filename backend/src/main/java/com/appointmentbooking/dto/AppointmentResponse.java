package com.appointmentbooking.dto;

import java.time.LocalDateTime;

import com.appointmentbooking.entity.AppointmentStatus;

public record AppointmentResponse(
    Long id,
    Long customerId,
    String customerName,
    String customerEmail,
    Long serviceId,
    String serviceName,
    Long availabilityId,
    LocalDateTime startsAt,
    LocalDateTime endsAt,
    AppointmentStatus status,
    String customerNotes
) {
}
