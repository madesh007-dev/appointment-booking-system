package com.appointmentbooking.dto;

public record DashboardResponse(
    long pendingApproval,
    long approved,
    long rejected,
    long cancelled,
    long completed
) {
}
