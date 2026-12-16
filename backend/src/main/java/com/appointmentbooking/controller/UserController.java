package com.appointmentbooking.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.appointmentbooking.dto.CustomerResponse;
import com.appointmentbooking.security.UserPrincipal;
import com.appointmentbooking.service.CustomerService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final CustomerService customerService;

    public UserController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/me")
    public CustomerResponse getProfile(@AuthenticationPrincipal UserPrincipal user) {
        return customerService.getProfile(user.getId());
    }
}
