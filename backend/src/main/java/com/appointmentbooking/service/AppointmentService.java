package com.appointmentbooking.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.appointmentbooking.config.BusinessTimeProperties;
import com.appointmentbooking.dto.AppointmentRequest;
import com.appointmentbooking.dto.AppointmentResponse;
import com.appointmentbooking.entity.Appointment;
import com.appointmentbooking.entity.AppointmentStatus;
import com.appointmentbooking.entity.Availability;
import com.appointmentbooking.entity.ServiceOffering;
import com.appointmentbooking.entity.User;
import com.appointmentbooking.exception.ApiException;
import com.appointmentbooking.repository.AppointmentRepository;
import com.appointmentbooking.repository.AvailabilityRepository;
import com.appointmentbooking.repository.ServiceRepository;
import com.appointmentbooking.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class AppointmentService {

    private static final Set<AppointmentStatus> RESERVING_STATUSES = Set.of(
        AppointmentStatus.PENDING_APPROVAL,
        AppointmentStatus.APPROVED
    );
    private static final long CUSTOMER_CANCELLATION_CUTOFF_HOURS = 24;

    private final AppointmentRepository appointmentRepository;
    private final AvailabilityRepository availabilityRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final BusinessTimeProperties businessTime;

    public AppointmentService(
        AppointmentRepository appointmentRepository,
        AvailabilityRepository availabilityRepository,
        ServiceRepository serviceRepository,
        UserRepository userRepository,
        BusinessTimeProperties businessTime
    ) {
        this.appointmentRepository = appointmentRepository;
        this.availabilityRepository = availabilityRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.businessTime = businessTime;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AppointmentResponse book(long customerId, AppointmentRequest request) {
        Availability availability = availabilityRepository.findByIdForUpdate(request.availabilityId())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Availability window not found"));
        ServiceOffering service = serviceRepository.findById(request.serviceId())
            .filter(ServiceOffering::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Active service not found"));
        User customer = userRepository.findById(customerId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Customer not found"));

        LocalDateTime startLocal = request.startsAt();
        LocalDateTime endLocal = startLocal.plusMinutes(service.getDurationMinutes());
        LocalDateTime startUtc = TimeConversion.toUtc(startLocal, businessTime);
        LocalDateTime endUtc = TimeConversion.toUtc(endLocal, businessTime);
        LocalDateTime windowStartLocal = TimeConversion.toLocal(availability.getStartsAtUtc(), businessTime);
        LocalDateTime windowEndLocal = TimeConversion.toLocal(availability.getEndsAtUtc(), businessTime);

        validateBookingTime(startLocal, endLocal, windowStartLocal, windowEndLocal);
        if (appointmentRepository.existsOverlappingActiveAppointment(
            availability.getId(),
            RESERVING_STATUSES,
            startUtc,
            endUtc
        )) {
            throw new ApiException(HttpStatus.CONFLICT, "The selected time is no longer available");
        }

        Appointment appointment = appointmentRepository.save(new Appointment(
            customer,
            service,
            availability,
            startUtc,
            endUtc,
            normalizeNotes(request.customerNotes())
        ));
        return toResponse(appointment);
    }

    public List<AppointmentResponse> listMine(long customerId, String range) {
        if (!"upcoming".equalsIgnoreCase(range) && !"history".equalsIgnoreCase(range)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Range must be 'upcoming' or 'history'");
        }
        LocalDateTime nowUtc = TimeConversion.toUtc(
            LocalDateTime.now(businessTime.getZone()),
            businessTime
        );
        Comparator<Appointment> order = Comparator.comparing(Appointment::getStartsAtUtc);
        if ("history".equalsIgnoreCase(range)) {
            order = order.reversed();
        }
        return appointmentRepository.findAllByCustomerIdOrderByStartsAtUtcDesc(customerId).stream()
            .filter(appointment -> isInRange(appointment, range, nowUtc))
            .sorted(order)
            .map(this::toResponse)
            .toList();
    }

    public AppointmentResponse getMine(long customerId, long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdAndCustomerId(appointmentId, customerId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Appointment not found"));
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancelMine(long customerId, long appointmentId) {
        Appointment appointment = appointmentRepository.findByIdAndCustomerIdForUpdate(appointmentId, customerId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (appointment.getStatus() != AppointmentStatus.PENDING_APPROVAL
            && appointment.getStatus() != AppointmentStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "This appointment cannot be cancelled");
        }

        LocalDateTime nowUtc = TimeConversion.toUtc(
            LocalDateTime.now(businessTime.getZone()),
            businessTime
        );
        if (nowUtc.plusHours(CUSTOMER_CANCELLATION_CUTOFF_HOURS).isAfter(appointment.getStartsAtUtc())) {
            throw new ApiException(HttpStatus.CONFLICT, "Appointments must be cancelled at least 24 hours ahead");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        return toResponse(appointment);
    }

    private void validateBookingTime(
        LocalDateTime start,
        LocalDateTime end,
        LocalDateTime windowStart,
        LocalDateTime windowEnd
    ) {
        if (!start.toLocalDate().equals(windowStart.toLocalDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Appointment date does not match the availability window");
        }
        if (start.isBefore(windowStart) || end.isAfter(windowEnd)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Appointment does not fit within the availability window");
        }
        if (!isQuarterHour(start)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Appointment start must use a 15-minute increment");
        }
        if (start.isBefore(LocalDateTime.now(businessTime.getZone()))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Appointments cannot be booked in the past");
        }
        if (!businessTime.getOpenDays().contains(start.getDayOfWeek().getValue())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Appointments are unavailable on this day");
        }
        if (start.toLocalTime().isBefore(businessTime.getOpenTime())
            || end.toLocalTime().isAfter(businessTime.getCloseTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Appointment must be within business hours");
        }
    }

    private boolean isInRange(Appointment appointment, String range, LocalDateTime nowUtc) {
        boolean upcoming = appointment.getStartsAtUtc().compareTo(nowUtc) >= 0
            && RESERVING_STATUSES.contains(appointment.getStatus());
        if ("upcoming".equalsIgnoreCase(range)) {
            return upcoming;
        }
        return !upcoming;
    }

    private boolean isQuarterHour(LocalDateTime value) {
        return value.getMinute() % 15 == 0 && value.getSecond() == 0 && value.getNano() == 0;
    }

    private String normalizeNotes(String notes) {
        if (notes == null || notes.isBlank()) {
            return null;
        }
        return notes.trim();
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
