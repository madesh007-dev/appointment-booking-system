package com.appointmentbooking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.appointmentbooking.config.BusinessTimeProperties;
import com.appointmentbooking.dto.AvailabilityRequest;
import com.appointmentbooking.dto.AvailabilityResponse;
import com.appointmentbooking.dto.AvailableSlotResponse;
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
public class AvailabilityService {

    private static final int SLOT_INCREMENT_MINUTES = 15;
    private static final List<AppointmentStatus> RESERVING_STATUSES = List.of(
        AppointmentStatus.PENDING_APPROVAL,
        AppointmentStatus.APPROVED
    );

    private final AvailabilityRepository availabilityRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final BusinessTimeProperties businessTime;

    public AvailabilityService(
        AvailabilityRepository availabilityRepository,
        AppointmentRepository appointmentRepository,
        ServiceRepository serviceRepository,
        UserRepository userRepository,
        BusinessTimeProperties businessTime
    ) {
        this.availabilityRepository = availabilityRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.businessTime = businessTime;
    }

    @Transactional
    public AvailabilityResponse create(AvailabilityRequest request, Long adminId) {
        validateWindow(request.startsAt(), request.endsAt());
        LocalDateTime startUtc = TimeConversion.toUtc(request.startsAt(), businessTime);
        LocalDateTime endUtc = TimeConversion.toUtc(request.endsAt(), businessTime);
        if (availabilityRepository.existsOverlappingWindow(startUtc, endUtc)) {
            throw new ApiException(HttpStatus.CONFLICT, "Availability windows cannot overlap");
        }
        User admin = userRepository.findById(adminId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Administrator not found"));
        Availability availability = availabilityRepository.save(new Availability(startUtc, endUtc, admin));
        return toResponse(availability);
    }

    public List<AvailabilityResponse> list(LocalDate date) {
        LocalDateTime startUtc = TimeConversion.startOfDayUtc(date, businessTime);
        LocalDateTime endUtc = TimeConversion.startOfDayUtc(date.plusDays(1), businessTime);
        return availabilityRepository
            .findAllByStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtc(startUtc, endUtc)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public List<AvailableSlotResponse> findAvailableSlots(long serviceId, LocalDate date) {
        ServiceOffering service = serviceRepository.findById(serviceId)
            .filter(ServiceOffering::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Service not found"));
        if (date.isBefore(LocalDate.now(businessTime.getZone())) || !isBusinessDay(date)) {
            return List.of();
        }

        LocalDateTime dayStartUtc = TimeConversion.startOfDayUtc(date, businessTime);
        LocalDateTime nextDayUtc = TimeConversion.startOfDayUtc(date.plusDays(1), businessTime);
        LocalDateTime nowUtc = TimeConversion.toUtc(LocalDateTime.now(businessTime.getZone()), businessTime);
        List<Availability> windows = availabilityRepository
            .findAllByStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtc(dayStartUtc, nextDayUtc);
        java.util.ArrayList<AvailableSlotResponse> slots = new java.util.ArrayList<>();

        for (Availability window : windows) {
            LocalDateTime startLocal = TimeConversion.toLocal(window.getStartsAtUtc(), businessTime);
            LocalDateTime endLocal = TimeConversion.toLocal(window.getEndsAtUtc(), businessTime);
            LocalDateTime slotStart = startLocal;
            List<com.appointmentbooking.entity.Appointment> occupied =
                appointmentRepository
                    .findAllByAvailabilityIdAndStatusInAndStartsAtUtcLessThanAndEndsAtUtcGreaterThan(
                        window.getId(),
                        RESERVING_STATUSES,
                        window.getEndsAtUtc(),
                        window.getStartsAtUtc()
                    );

            while (!slotStart.plusMinutes(service.getDurationMinutes()).isAfter(endLocal)) {
                LocalDateTime slotEnd = slotStart.plusMinutes(service.getDurationMinutes());
                LocalDateTime slotStartUtc = TimeConversion.toUtc(slotStart, businessTime);
                LocalDateTime slotEndUtc = TimeConversion.toUtc(slotEnd, businessTime);
                boolean conflicts = occupied.stream().anyMatch(appointment ->
                    appointment.getStartsAtUtc().isBefore(slotEndUtc)
                        && appointment.getEndsAtUtc().isAfter(slotStartUtc)
                );
                if (!slotStartUtc.isBefore(nowUtc) && !conflicts) {
                    slots.add(new AvailableSlotResponse(window.getId(), slotStart, slotEnd));
                }
                slotStart = slotStart.plusMinutes(SLOT_INCREMENT_MINUTES);
            }
        }
        return List.copyOf(slots);
    }

    @Transactional
    public void delete(long id) {
        Availability availability = availabilityRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Availability window not found"));
        availabilityRepository.delete(availability);
    }

    private void validateWindow(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Availability end must be after its start");
        }
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Availability windows must be within one business day");
        }
        if (!isBusinessDay(start.toLocalDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Availability can only be created on business days");
        }
        if (start.toLocalTime().isBefore(businessTime.getOpenTime())
            || end.toLocalTime().isAfter(businessTime.getCloseTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Availability must be within business hours");
        }
        if (!isQuarterHour(start) || !isQuarterHour(end)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Availability boundaries must use 15-minute increments");
        }
        if (start.isBefore(LocalDateTime.now(businessTime.getZone()))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Availability cannot be created in the past");
        }
    }

    private boolean isBusinessDay(LocalDate date) {
        return businessTime.getOpenDays().contains(date.getDayOfWeek().getValue());
    }

    private boolean isQuarterHour(LocalDateTime value) {
        return value.getMinute() % SLOT_INCREMENT_MINUTES == 0
            && value.getSecond() == 0
            && value.getNano() == 0;
    }

    private AvailabilityResponse toResponse(Availability availability) {
        return new AvailabilityResponse(
            availability.getId(),
            TimeConversion.toLocal(availability.getStartsAtUtc(), businessTime),
            TimeConversion.toLocal(availability.getEndsAtUtc(), businessTime)
        );
    }
}
