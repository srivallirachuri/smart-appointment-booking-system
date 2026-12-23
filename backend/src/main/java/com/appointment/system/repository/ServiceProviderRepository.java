package com.appointment.system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appointment.system.entity.ServiceProvider;

public interface ServiceProviderRepository
        extends JpaRepository<ServiceProvider, Integer> {

    Optional<ServiceProvider> findByUser_UserId(Integer userId);

    boolean existsByUser_UserId(Integer userId);

    List<ServiceProvider> findByCategory_CategoryId(Integer categoryId);
}