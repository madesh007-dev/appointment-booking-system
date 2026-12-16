package com.appointmentbooking.controller;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.appointmentbooking.dto.AppointmentResponse;
import com.appointmentbooking.dto.AvailabilityRequest;
import com.appointmentbooking.dto.AvailabilityResponse;
import com.appointmentbooking.dto.CustomerResponse;
import com.appointmentbooking.dto.DashboardResponse;
import com.appointmentbooking.dto.ServiceRequest;
import com.appointmentbooking.dto.ServiceResponse;
import com.appointmentbooking.dto.StatusUpdateRequest;
import com.appointmentbooking.security.UserPrincipal;
import com.appointmentbooking.service.AdminService;
import com.appointmentbooking.service.AvailabilityService;
import com.appointmentbooking.service.ServiceCatalogService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AvailabilityService availabilityService;
    private final ServiceCatalogService serviceCatalogService;

    public AdminController(
        AdminService adminService,
        AvailabilityService availabilityService,
        ServiceCatalogService serviceCatalogService
    ) {
        this.adminService = adminService;
        this.availabilityService = availabilityService;
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/appointments")
    public List<AppointmentResponse> appointments(
        @RequestParam(required = false) String email,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return adminService.searchAppointments(email, date);
    }

    @PatchMapping("/appointments/{id}/status")
    public AppointmentResponse updateStatus(
        @PathVariable long id,
        @Valid @RequestBody StatusUpdateRequest request
    ) {
        return adminService.updateStatus(id, request.status());
    }

    @GetMapping("/customers")
    public List<CustomerResponse> customers() {
        return adminService.listCustomers();
    }

    @GetMapping("/services")
    public List<ServiceResponse> allServices() {
        return serviceCatalogService.listAll();
    }

    @PostMapping("/services")
    public ResponseEntity<ServiceResponse> createService(@Valid @RequestBody ServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceCatalogService.create(request));
    }

    @PutMapping("/services/{id}")
    public ServiceResponse updateService(@PathVariable long id, @Valid @RequestBody ServiceRequest request) {
        return serviceCatalogService.update(id, request);
    }

    @DeleteMapping("/services/{id}")
    public ResponseEntity<Void> deactivateService(@PathVariable long id) {
        serviceCatalogService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/availability")
    public ResponseEntity<AvailabilityResponse> createAvailability(
        @AuthenticationPrincipal UserPrincipal admin,
        @Valid @RequestBody AvailabilityRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(availabilityService.create(request, admin.getId()));
    }

    @GetMapping("/availability")
    public List<AvailabilityResponse> availability(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return availabilityService.list(date);
    }

    @DeleteMapping("/availability/{id}")
    public ResponseEntity<Void> deleteAvailability(@PathVariable long id) {
        availabilityService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
