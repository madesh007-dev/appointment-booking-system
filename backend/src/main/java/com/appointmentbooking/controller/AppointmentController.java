package com.appointmentbooking.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.appointmentbooking.dto.AppointmentRequest;
import com.appointmentbooking.dto.AppointmentResponse;
import com.appointmentbooking.security.UserPrincipal;
import com.appointmentbooking.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> book(
        @AuthenticationPrincipal UserPrincipal customer,
        @Valid @RequestBody AppointmentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(appointmentService.book(customer.getId(), request));
    }

    @GetMapping
    public List<AppointmentResponse> listMine(
        @AuthenticationPrincipal UserPrincipal customer,
        @RequestParam(defaultValue = "upcoming") String range
    ) {
        return appointmentService.listMine(customer.getId(), range);
    }

    @GetMapping("/{id}")
    public AppointmentResponse getMine(
        @AuthenticationPrincipal UserPrincipal customer,
        @PathVariable long id
    ) {
        return appointmentService.getMine(customer.getId(), id);
    }

    @PostMapping("/{id}/cancel")
    public AppointmentResponse cancelMine(
        @AuthenticationPrincipal UserPrincipal customer,
        @PathVariable long id
    ) {
        return appointmentService.cancelMine(customer.getId(), id);
    }
}
