package com.appointment.system.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.appointment.system.dto.ServiceOfferingResponseDTO;
import com.appointment.system.service.ServiceOfferingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

import com.appointment.system.dto.ServiceOfferingRequestDTO;
@RestController
@RequestMapping("/api/services")
public class ServiceOfferingController {

    private final ServiceOfferingService serviceOfferingService;

    public ServiceOfferingController(ServiceOfferingService serviceOfferingService) {
        this.serviceOfferingService = serviceOfferingService;
    }

    @GetMapping
    public List<ServiceOfferingResponseDTO> getAllServices() {
        return serviceOfferingService.getAllServices();
    }
    @PostMapping
    public ResponseEntity<ServiceOfferingResponseDTO> createService(
            @Valid @RequestBody ServiceOfferingRequestDTO request) {

        ServiceOfferingResponseDTO response =
                serviceOfferingService.createService(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{serviceId}")
    public ServiceOfferingResponseDTO getServiceById(
            @PathVariable Integer serviceId) {

        return serviceOfferingService.getServiceById(serviceId);
    }
    @PutMapping("/{serviceId}")
    public ServiceOfferingResponseDTO updateService(
            @PathVariable Integer serviceId,
            @Valid @RequestBody ServiceOfferingRequestDTO request) {

        return serviceOfferingService.updateService(serviceId, request);
    }
    @DeleteMapping("/{serviceId}")
    public ResponseEntity<String> deleteService(
            @PathVariable Integer serviceId) {

        serviceOfferingService.deleteService(serviceId);

        return ResponseEntity.ok("Service deleted successfully");
    }
}