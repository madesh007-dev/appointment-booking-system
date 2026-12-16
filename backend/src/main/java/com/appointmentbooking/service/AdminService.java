package com.appointmentbooking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.appointmentbooking.config.BusinessTimeProperties;
import com.appointmentbooking.dto.AppointmentResponse;
import com.appointmentbooking.dto.CustomerResponse;
import com.appointmentbooking.dto.DashboardResponse;
import com.appointmentbooking.entity.Appointment;
import com.appointmentbooking.entity.AppointmentStatus;
import com.appointmentbooking.exception.ApiException;
import com.appointmentbooking.repository.AppointmentRepository;
import com.appointmentbooking.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final BusinessTimeProperties businessTime;

    public AdminService(
        AppointmentRepository appointmentRepository,
        UserRepository userRepository,
        BusinessTimeProperties businessTime
    ) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.businessTime = businessTime;
    }

    public DashboardResponse dashboard() {
        return new DashboardResponse(
            appointmentRepository.countByStatus(AppointmentStatus.PENDING_APPROVAL),
            appointmentRepository.countByStatus(AppointmentStatus.APPROVED),
            appointmentRepository.countByStatus(AppointmentStatus.REJECTED),
            appointmentRepository.countByStatus(AppointmentStatus.CANCELLED),
            appointmentRepository.countByStatus(AppointmentStatus.COMPLETED)
        );
    }

    public List<AppointmentResponse> searchAppointments(String email, LocalDate date) {
        List<Appointment> appointments;
        String emailFilter = email == null ? "" : email.trim();
        if (date != null) {
            LocalDateTime fromUtc = TimeConversion.startOfDayUtc(date, businessTime);
            LocalDateTime toUtc = TimeConversion.startOfDayUtc(date.plusDays(1), businessTime);
            if (emailFilter.isEmpty()) {
                appointments = appointmentRepository
                    .findAllByStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtcAsc(
                        fromUtc,
                        toUtc
                    );
            } else {
                appointments = appointmentRepository
                    .findAllByCustomerEmailContainingIgnoreCaseAndStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtcAsc(
                        emailFilter,
                        fromUtc,
                        toUtc
                    );
            }
        } else if (emailFilter.isEmpty()) {
            appointments = appointmentRepository.findAllByOrderByStartsAtUtcDesc();
        } else {
            appointments = appointmentRepository.findAllByCustomerEmailContainingIgnoreCaseOrderByStartsAtUtcDesc(
                emailFilter
            );
        }
        return appointments.stream().map(this::toResponse).toList();
    }

    @Transactional
    public AppointmentResponse updateStatus(long appointmentId, AppointmentStatus nextStatus) {
        Appointment appointment = appointmentRepository.findByIdForUpdate(appointmentId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (!isAllowedTransition(appointment.getStatus(), nextStatus)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Appointment cannot transition from " + appointment.getStatus() + " to " + nextStatus
            );
        }
        appointment.setStatus(nextStatus);
        return toResponse(appointment);
    }

    public List<CustomerResponse> listCustomers() {
        return userRepository.findAllCustomers().stream()
            .map(user -> new CustomerResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.isEnabled()
            ))
            .toList();
    }

    private boolean isAllowedTransition(AppointmentStatus current, AppointmentStatus next) {
        if (current == AppointmentStatus.PENDING_APPROVAL) {
            return next == AppointmentStatus.APPROVED
                || next == AppointmentStatus.REJECTED
                || next == AppointmentStatus.CANCELLED;
        }
        return current == AppointmentStatus.APPROVED
            && (next == AppointmentStatus.CANCELLED || next == AppointmentStatus.COMPLETED);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
            appointment.getId(),
            appointment.getCustomer().getId(),
            appointment.getCustomer().getFullName(),
            appointment.getCustomer().getEmail(),
            appointment.getService().getId(),
            appointment.getService().getName(),
            appointment.getAvailability().getId(),
            TimeConversion.toLocal(appointment.getStartsAtUtc(), businessTime),
            TimeConversion.toLocal(appointment.getEndsAtUtc(), businessTime),
            appointment.getStatus(),
            appointment.getCustomerNotes()
        );
    }
}
