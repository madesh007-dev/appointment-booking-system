package com.appointmentbooking.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.appointmentbooking.entity.Availability;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Availability a where a.id = :id")
    Optional<Availability> findByIdForUpdate(@Param("id") Long id);

    List<Availability> findAllByStartsAtUtcGreaterThanEqualAndStartsAtUtcLessThanOrderByStartsAtUtc(
        LocalDateTime start,
        LocalDateTime end
    );

    @Query("""
        select case when count(a) > 0 then true else false end
        from Availability a
        where a.startsAtUtc < :requestedEnd and a.endsAtUtc > :requestedStart
        """)
    boolean existsOverlappingWindow(
        @Param("requestedStart") LocalDateTime requestedStart,
        @Param("requestedEnd") LocalDateTime requestedEnd
    );
}
