package com.appointmentbooking.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.appointmentbooking.dto.CustomerResponse;
import com.appointmentbooking.exception.ApiException;
import com.appointmentbooking.repository.UserRepository;

@Service
public class CustomerService {

    private final UserRepository userRepository;

    public CustomerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CustomerResponse getProfile(long userId) {
        return userRepository.findById(userId)
            .map(user -> new CustomerResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.isEnabled()
            ))
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
