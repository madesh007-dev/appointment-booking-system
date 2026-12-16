package com.appointmentbooking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.appointmentbooking.dto.ServiceRequest;
import com.appointmentbooking.dto.ServiceResponse;
import com.appointmentbooking.entity.ServiceOffering;
import com.appointmentbooking.repository.ServiceRepository;

@ExtendWith(MockitoExtension.class)
class ServiceCatalogServiceTest {

    @Mock
    private ServiceRepository serviceRepository;

    private ServiceCatalogService serviceCatalogService;

    @BeforeEach
    void setUp() {
        serviceCatalogService = new ServiceCatalogService(serviceRepository);
    }

    @Test
    void createServiceDefaultsToActiveAndPreservesDurationAndPrice() {
        when(serviceRepository.save(any(ServiceOffering.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceResponse response = serviceCatalogService.create(new ServiceRequest(
            "Consultation",
            "Initial consultation",
            45,
            new BigDecimal("50.00"),
            null
        ));

        assertEquals("Consultation", response.name());
        assertEquals(45, response.durationMinutes());
        assertEquals(new BigDecimal("50.00"), response.price());
        assertTrue(response.active());
        verify(serviceRepository).save(any(ServiceOffering.class));
    }
}
