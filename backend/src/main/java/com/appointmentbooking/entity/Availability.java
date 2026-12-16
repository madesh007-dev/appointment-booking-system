package com.appointmentbooking.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "availability")
public class Availability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "starts_at_utc", nullable = false)
    private LocalDateTime startsAtUtc;

    @Column(name = "ends_at_utc", nullable = false)
    private LocalDateTime endsAtUtc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Availability() {
    }

    public Availability(LocalDateTime startsAtUtc, LocalDateTime endsAtUtc, User createdBy) {
        this.startsAtUtc = startsAtUtc;
        this.endsAtUtc = endsAtUtc;
        this.createdBy = createdBy;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getStartsAtUtc() {
        return startsAtUtc;
    }

    public LocalDateTime getEndsAtUtc() {
        return endsAtUtc;
    }
}
