package com.appointment.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.appointment.system.entity.ServiceCategory;

public interface ServiceCategoryRepository
        extends JpaRepository<ServiceCategory, Integer> {

}