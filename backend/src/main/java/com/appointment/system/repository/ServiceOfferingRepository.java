package com.appointment.system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appointment.system.entity.ServiceOffering;

public interface ServiceOfferingRepository
        extends JpaRepository<ServiceOffering, Integer> {

    List<ServiceOffering> findByProvider_ProviderId(Integer providerId);
    List<ServiceOffering> findByActiveTrue();
}