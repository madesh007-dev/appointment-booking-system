package com.appointmentbooking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.appointmentbooking.config.BusinessTimeProperties;
import com.appointmentbooking.entity.Appointment;
import com.appointmentbooking.entity.Availability;
import com.appointmentbooking.entity.ServiceOffering;
import com.appointmentbooking.repository.AppointmentRepository;
import com.appointmentbooking.repository.AvailabilityRepository;
import com.appointmentbooking.repository.ServiceRepository;
import com.appointmentbooking.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private AvailabilityRepository availabilityRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Availability availability;

    @Mock
    private ServiceOffering service;

    private BusinessTimeProperties businessTime;
    private AvailabilityService availabilityService;
    private LocalDate date;
    private LocalDateTime startUtc;
    private LocalDateTime endUtc;

    @BeforeEach
    void setUp() {
        businessTime = new BusinessTimeProperties();
        availabilityService = new AvailabilityService(
            availabilityRepository,
            appointmentRepository,
            serviceRepository,
            userRepository,
            businessTime
        );
        date = LocalDate.now(businessTime.getZone()).plusDays(2);
        while (date.getDayOfWeek().getValue() > 5) {
            date = date.plusDays(1);
        }
        startUtc = TimeConversion.toUtc(date.atTime(10, 0), businessTime);
        endUtc = TimeConversion.toUtc(date.atTime(11, 0), businessTime);
    }

    @Test
    void generatesServiceSizedSlotsOn15MinuteCadence() {
        when(serviceRepository.findById(3L)).thenReturn(Optional.of(service));
        when(service.isActive()).thenReturn(true);
        when(service.getDurationMinutes()).thenReturn(45);
        when(availabilityRepository
            .findAllByStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtc(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
            ))
            .thenReturn(List.of(availability));
        when(availability.getId()).thenReturn(12L);
        when(availability.getStartsAtUtc()).thenReturn(startUtc);
        when(availability.getEndsAtUtc()).thenReturn(endUtc);
        when(appointmentRepository
            .findAllByAvailabilityIdAndStatusInAndStartsAtUtcLessThanAndEndsAtUtcGreaterThan(
                12L,
                List.of(
                    com.appointmentbooking.entity.AppointmentStatus.PENDING_APPROVAL,
                    com.appointmentbooking.entity.AppointmentStatus.APPROVED
                ),
                endUtc,
                startUtc
            ))
            .thenReturn(List.of());

        var slots = availabilityService.findAvailableSlots(3L, date);

        assertEquals(2, slots.size());
        assertEquals(date.atTime(10, 0), slots.get(0).startsAt());
        assertEquals(date.atTime(10, 15), slots.get(1).startsAt());
        assertEquals(date.atTime(11, 0), slots.get(1).endsAt());
    }

    @Test
    void doesNotReturnSlotsThatOverlapAnExistingAppointment() {
        when(serviceRepository.findById(3L)).thenReturn(Optional.of(service));
        when(service.isActive()).thenReturn(true);
        when(service.getDurationMinutes()).thenReturn(45);
        when(availabilityRepository
            .findAllByStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtc(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
            ))
            .thenReturn(List.of(availability));
        when(availability.getId()).thenReturn(12L);
        when(availability.getStartsAtUtc()).thenReturn(startUtc);
        when(availability.getEndsAtUtc()).thenReturn(endUtc);
        Appointment booked = org.mockito.Mockito.mock(Appointment.class);
        when(booked.getStartsAtUtc()).thenReturn(startUtc);
        when(booked.getEndsAtUtc()).thenReturn(startUtc.plusMinutes(45));
        when(appointmentRepository
            .findAllByAvailabilityIdAndStatusInAndStartsAtUtcLessThanAndEndsAtUtcGreaterThan(
                12L,
                List.of(
                    com.appointmentbooking.entity.AppointmentStatus.PENDING_APPROVAL,
                    com.appointmentbooking.entity.AppointmentStatus.APPROVED
                ),
                endUtc,
                startUtc
            ))
            .thenReturn(List.of(booked));

        var slots = availabilityService.findAvailableSlots(3L, date);

        assertEquals(List.of(), slots);
    }
}
