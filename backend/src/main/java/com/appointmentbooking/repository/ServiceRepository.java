package com.appointmentbooking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appointmentbooking.entity.ServiceOffering;

public interface ServiceRepository extends JpaRepository<ServiceOffering, Long> {
    List<ServiceOffering> findAllByActiveTrueOrderByNameAsc();
}
