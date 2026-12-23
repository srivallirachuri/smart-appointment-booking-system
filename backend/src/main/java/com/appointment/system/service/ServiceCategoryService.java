package com.appointment.system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.appointment.system.entity.ServiceCategory;
import com.appointment.system.repository.ServiceCategoryRepository;

@Service
public class ServiceCategoryService {

    private final ServiceCategoryRepository categoryRepository;

    public ServiceCategoryService(
            ServiceCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<ServiceCategory> getAllCategories() {
        return categoryRepository.findAll();
    }
}