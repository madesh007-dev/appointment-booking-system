package com.appointmentbooking.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceOffering service;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "availability_id", nullable = false)
    private Availability availability;

    @Column(name = "starts_at_utc", nullable = false)
    private LocalDateTime startsAtUtc;

    @Column(name = "ends_at_utc", nullable = false)
    private LocalDateTime endsAtUtc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private AppointmentStatus status = AppointmentStatus.PENDING_APPROVAL;

    @Column(name = "customer_notes", length = 1000)
    private String customerNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Appointment() {
    }

    public Appointment(
        User customer,
        ServiceOffering service,
        Availability availability,
        LocalDateTime startsAtUtc,
        LocalDateTime endsAtUtc,
        String customerNotes
    ) {
        this.customer = customer;
        this.service = service;
        this.availability = availability;
        this.startsAtUtc = startsAtUtc;
        this.endsAtUtc = endsAtUtc;
        this.customerNotes = customerNotes;
        this.status = AppointmentStatus.PENDING_APPROVAL;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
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

    public User getCustomer() {
        return customer;
    }

    public ServiceOffering getService() {
        return service;
    }

    public Availability getAvailability() {
        return availability;
    }

    public LocalDateTime getStartsAtUtc() {
        return startsAtUtc;
    }

    public LocalDateTime getEndsAtUtc() {
        return endsAtUtc;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public String getCustomerNotes() {
        return customerNotes;
    }
}
