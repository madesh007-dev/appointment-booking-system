package com.appointmentbooking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
import com.appointmentbooking.dto.AppointmentRequest;
import com.appointmentbooking.dto.AppointmentResponse;
import com.appointmentbooking.entity.Appointment;
import com.appointmentbooking.entity.Availability;
import com.appointmentbooking.entity.ServiceOffering;
import com.appointmentbooking.entity.User;
import com.appointmentbooking.exception.ApiException;
import com.appointmentbooking.repository.AppointmentRepository;
import com.appointmentbooking.repository.AvailabilityRepository;
import com.appointmentbooking.repository.ServiceRepository;
import com.appointmentbooking.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private AvailabilityRepository availabilityRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Availability availability;

    @Mock
    private ServiceOffering service;

    @Mock
    private User customer;

    private AppointmentService appointmentService;

    private BusinessTimeProperties businessTime;
    private LocalDateTime start;
    private LocalDateTime startUtc;
    private LocalDateTime endUtc;

    @BeforeEach
    void setUp() {
        businessTime = new BusinessTimeProperties();
        appointmentService = new AppointmentService(
            appointmentRepository,
            availabilityRepository,
            serviceRepository,
            userRepository,
            businessTime
        );
        LocalDate date = LocalDate.now(businessTime.getZone()).plusDays(2);
        while (date.getDayOfWeek().getValue() > 5) {
            date = date.plusDays(1);
        }
        start = date.atTime(10, 0);
        LocalDateTime end = date.atTime(19, 0);
        startUtc = TimeConversion.toUtc(start, businessTime);
        endUtc = TimeConversion.toUtc(end, businessTime);
    }

    @Test
    void bookCreatesPendingAppointmentForAvailableSlot() {
        when(availabilityRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(availability));
        when(availability.getId()).thenReturn(12L);
        when(availability.getStartsAtUtc()).thenReturn(startUtc);
        when(availability.getEndsAtUtc()).thenReturn(endUtc);
        when(serviceRepository.findById(3L)).thenReturn(Optional.of(service));
        when(service.isActive()).thenReturn(true);
        when(service.getId()).thenReturn(3L);
        when(service.getName()).thenReturn("Consultation");
        when(service.getDurationMinutes()).thenReturn(45);
        when(userRepository.findById(7L)).thenReturn(Optional.of(customer));
        when(customer.getId()).thenReturn(7L);
        when(customer.getFullName()).thenReturn("Taylor Customer");
        when(customer.getEmail()).thenReturn("taylor@example.test");
        when(appointmentRepository.existsOverlappingActiveAppointment(
            eq(12L),
            anyCollection(),
            eq(startUtc),
            eq(startUtc.plusMinutes(45))
        )).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentResponse response = appointmentService.book(
            7L,
            new AppointmentRequest(3, 12, start, "First visit")
        );

        assertEquals(7L, response.customerId());
        assertEquals(3L, response.serviceId());
        assertEquals(start, response.startsAt());
        assertEquals(start.plusMinutes(45), response.endsAt());
        assertEquals("PENDING_APPROVAL", response.status().name());
        verify(availabilityRepository).findByIdForUpdate(12L);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void bookRejectsAnOverlappingActiveAppointment() {
        when(availabilityRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(availability));
        when(availability.getId()).thenReturn(12L);
        when(availability.getStartsAtUtc()).thenReturn(startUtc);
        when(availability.getEndsAtUtc()).thenReturn(endUtc);
        when(serviceRepository.findById(3L)).thenReturn(Optional.of(service));
        when(service.isActive()).thenReturn(true);
        when(service.getDurationMinutes()).thenReturn(45);
        when(userRepository.findById(7L)).thenReturn(Optional.of(customer));
        when(appointmentRepository.existsOverlappingActiveAppointment(
            eq(12L),
            anyCollection(),
            eq(startUtc),
            eq(startUtc.plusMinutes(45))
        )).thenReturn(true);

        ApiException exception = assertThrows(
            ApiException.class,
            () -> appointmentService.book(7L, new AppointmentRequest(3, 12, start, null))
        );

        assertEquals(409, exception.getStatus().value());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void customerCanCancelMoreThan24HoursBeforeStart() {
        when(customer.getId()).thenReturn(7L);
        when(customer.getFullName()).thenReturn("Taylor Customer");
        when(customer.getEmail()).thenReturn("taylor@example.test");
        when(service.getId()).thenReturn(3L);
        when(service.getName()).thenReturn("Consultation");
        when(availability.getId()).thenReturn(12L);
        LocalDateTime futureLocal = LocalDateTime.now(businessTime.getZone())
            .plusDays(3)
            .withHour(10)
            .withMinute(0)
            .withSecond(0)
            .withNano(0);
        LocalDateTime futureUtc = TimeConversion.toUtc(futureLocal, businessTime);
        Appointment appointment = new Appointment(
            customer,
            service,
            availability,
            futureUtc,
            futureUtc.plusMinutes(45),
            null
        );
        when(appointmentRepository.findByIdAndCustomerIdForUpdate(22L, 7L))
            .thenReturn(Optional.of(appointment));

        AppointmentResponse response = appointmentService.cancelMine(7L, 22L);

        assertEquals("CANCELLED", response.status().name());
        verify(appointmentRepository).findByIdAndCustomerIdForUpdate(22L, 7L);
    }

    @Test
    void customerCannotCancelWithin24HoursOfStart() {
        LocalDateTime soonLocal = LocalDateTime.now(businessTime.getZone())
            .plusHours(12)
            .withSecond(0)
            .withNano(0);
        LocalDateTime soonUtc = TimeConversion.toUtc(soonLocal, businessTime);
        Appointment appointment = new Appointment(
            customer,
            service,
            availability,
            soonUtc,
            soonUtc.plusMinutes(45),
            null
        );
        when(appointmentRepository.findByIdAndCustomerIdForUpdate(22L, 7L))
            .thenReturn(Optional.of(appointment));

        ApiException exception = assertThrows(
            ApiException.class,
            () -> appointmentService.cancelMine(7L, 22L)
        );

        assertEquals(409, exception.getStatus().value());
    }

    @Test
    void upcomingAppointmentsAreOrderedSoonestFirst() {
        when(customer.getId()).thenReturn(7L);
        when(customer.getFullName()).thenReturn("Taylor Customer");
        when(customer.getEmail()).thenReturn("taylor@example.test");
        when(service.getId()).thenReturn(3L);
        when(service.getName()).thenReturn("Consultation");
        when(availability.getId()).thenReturn(12L);

        LocalDateTime soonerLocal = LocalDate.now(businessTime.getZone()).plusDays(3).atTime(10, 0);
        LocalDateTime laterLocal = soonerLocal.plusDays(1);
        Appointment later = new Appointment(
            customer,
            service,
            availability,
            TimeConversion.toUtc(laterLocal, businessTime),
            TimeConversion.toUtc(laterLocal.plusMinutes(45), businessTime),
            null
        );
        Appointment sooner = new Appointment(
            customer,
            service,
            availability,
            TimeConversion.toUtc(soonerLocal, businessTime),
            TimeConversion.toUtc(soonerLocal.plusMinutes(45), businessTime),
            null
        );
        when(appointmentRepository.findAllByCustomerIdOrderByStartsAtUtcDesc(7L))
            .thenReturn(List.of(later, sooner));

        List<AppointmentResponse> responses = appointmentService.listMine(7L, "upcoming");

        assertEquals(soonerLocal, responses.get(0).startsAt());
        assertEquals(laterLocal, responses.get(1).startsAt());
    }
}
