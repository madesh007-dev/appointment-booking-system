package com.appointmentbooking.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.appointmentbooking.entity.Appointment;
import com.appointmentbooking.entity.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
        select case when count(a) > 0 then true else false end
        from Appointment a
        where a.availability.id = :availabilityId
          and a.status in :statuses
          and a.startsAtUtc < :requestedEnd
          and a.endsAtUtc > :requestedStart
        """)
    boolean existsOverlappingActiveAppointment(
        @Param("availabilityId") Long availabilityId,
        @Param("statuses") Collection<AppointmentStatus> statuses,
        @Param("requestedStart") LocalDateTime requestedStart,
        @Param("requestedEnd") LocalDateTime requestedEnd
    );

    List<Appointment> findAllByAvailabilityIdAndStatusInAndStartsAtUtcLessThanAndEndsAtUtcGreaterThan(
        Long availabilityId,
        Collection<AppointmentStatus> statuses,
        LocalDateTime requestedEnd,
        LocalDateTime requestedStart
    );

    List<Appointment> findAllByCustomerIdOrderByStartsAtUtcDesc(Long customerId);

    Optional<Appointment> findByIdAndCustomerId(Long id, Long customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.id = :id and a.customer.id = :customerId")
    Optional<Appointment> findByIdAndCustomerIdForUpdate(
        @Param("id") Long id,
        @Param("customerId") Long customerId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.id = :id")
    Optional<Appointment> findByIdForUpdate(@Param("id") Long id);

    List<Appointment> findAllByOrderByStartsAtUtcDesc();

    List<Appointment> findAllByCustomerEmailContainingIgnoreCaseAndStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtcAsc(
        String email,
        LocalDateTime from,
        LocalDateTime to
    );

    List<Appointment> findAllByCustomerEmailContainingIgnoreCaseOrderByStartsAtUtcDesc(String email);

    List<Appointment> findAllByStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtcAsc(
        LocalDateTime from,
        LocalDateTime to
    );

    long countByStatus(AppointmentStatus status);
}
