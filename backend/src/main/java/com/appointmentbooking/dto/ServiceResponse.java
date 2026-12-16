package com.appointmentbooking.dto;

import java.math.BigDecimal;

public record ServiceResponse(
    Long id,
    String name,
    String description,
    int durationMinutes,
    BigDecimal price,
    boolean active
) {
}
