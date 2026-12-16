package com.appointmentbooking.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.appointmentbooking.dto.ServiceResponse;
import com.appointmentbooking.service.ServiceCatalogService;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceCatalogService serviceCatalogService;

    public ServiceController(ServiceCatalogService serviceCatalogService) {
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping
    public List<ServiceResponse> listServices() {
        return serviceCatalogService.listActive();
    }

    @GetMapping("/{id}")
    public ServiceResponse getService(@PathVariable long id) {
        return serviceCatalogService.getActive(id);
    }
}
