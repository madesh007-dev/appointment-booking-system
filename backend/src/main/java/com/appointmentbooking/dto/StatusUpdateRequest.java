package com.appointmentbooking.dto;

import com.appointmentbooking.entity.AppointmentStatus;

import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull AppointmentStatus status) {
}
