package com.appointmentbooking.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.appointmentbooking.dto.ServiceRequest;
import com.appointmentbooking.dto.ServiceResponse;
import com.appointmentbooking.entity.ServiceOffering;
import com.appointmentbooking.exception.ApiException;
import com.appointmentbooking.repository.ServiceRepository;

@Service
@Transactional(readOnly = true)
public class ServiceCatalogService {

    private final ServiceRepository serviceRepository;

    public ServiceCatalogService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public List<ServiceResponse> listActive() {
        return serviceRepository.findAllByActiveTrueOrderByNameAsc().stream()
            .map(ServiceCatalogService::toResponse)
            .toList();
    }

    public List<ServiceResponse> listAll() {
        return serviceRepository.findAll().stream()
            .sorted(java.util.Comparator.comparing(ServiceOffering::getName, String.CASE_INSENSITIVE_ORDER))
            .map(ServiceCatalogService::toResponse)
            .toList();
    }

    public ServiceResponse getActive(long id) {
        ServiceOffering service = serviceRepository.findById(id)
            .filter(ServiceOffering::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Service not found"));
        return toResponse(service);
    }

    @Transactional
    public ServiceResponse create(ServiceRequest request) {
        ServiceOffering service = new ServiceOffering(
            request.name().trim(),
            request.description().trim(),
            request.durationMinutes(),
            request.price()
        );
        if (request.active() != null) {
            service.update(
                service.getName(),
                service.getDescription(),
                service.getDurationMinutes(),
                service.getPrice(),
                request.active()
            );
        }
        return toResponse(serviceRepository.save(service));
    }

    @Transactional
    public ServiceResponse update(long id, ServiceRequest request) {
        ServiceOffering service = serviceRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Service not found"));
        service.update(
            request.name().trim(),
            request.description().trim(),
            request.durationMinutes(),
            request.price(),
            request.active() == null ? service.isActive() : request.active()
        );
        return toResponse(service);
    }

    @Transactional
    public void deactivate(long id) {
        ServiceOffering service = serviceRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Service not found"));
        service.update(
            service.getName(),
            service.getDescription(),
            service.getDurationMinutes(),
            service.getPrice(),
            false
        );
    }

    public static ServiceResponse toResponse(ServiceOffering service) {
        return new ServiceResponse(
            service.getId(),
            service.getName(),
            service.getDescription(),
            service.getDurationMinutes(),
            service.getPrice(),
            service.isActive()
        );
    }
}
