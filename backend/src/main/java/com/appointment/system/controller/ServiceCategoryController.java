package com.appointment.system.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.appointment.system.entity.ServiceCategory;
import com.appointment.system.service.ServiceCategoryService;

@RestController
@RequestMapping("/api/categories")
public class ServiceCategoryController {

    private final ServiceCategoryService categoryService;

    public ServiceCategoryController(
            ServiceCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<ServiceCategory> getAllCategories() {
        return categoryService.getAllCategories();
    }
}