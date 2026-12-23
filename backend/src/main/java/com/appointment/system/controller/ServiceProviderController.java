package com.appointment.system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.appointment.system.dto.ServiceProviderRequestDTO;
import com.appointment.system.dto.ServiceProviderResponseDTO;
import com.appointment.system.service.ServiceProviderService;
import com.appointment.system.service.UserService;
import com.appointment.system.dto.ProviderRegistrationRequestDTO;


@RestController
@RequestMapping("/api/providers")
public class ServiceProviderController {

    private final ServiceProviderService providerService;
    private final UserService userService;
    public ServiceProviderController(
            ServiceProviderService providerService,
            UserService userService) {

        this.providerService = providerService;
        this.userService = userService;
    }
    // Create provider
    @PostMapping
    public ResponseEntity<ServiceProviderResponseDTO> createProvider(
            @Valid @RequestBody ServiceProviderRequestDTO request) {

        ServiceProviderResponseDTO response =
                providerService.createProvider(request);

        return new ResponseEntity<>(
                response,
                HttpStatus.CREATED);
    }

    // Get all providers
    @GetMapping
    public ResponseEntity<List<ServiceProviderResponseDTO>> getAllProviders() {

        return ResponseEntity.ok(
                providerService.getAllProviders());
    }

    // Get provider by ID
    @GetMapping("/{providerId}")
    public ResponseEntity<ServiceProviderResponseDTO> getProviderById(
            @PathVariable Integer providerId) {

        return ResponseEntity.ok(
                providerService.getProviderById(providerId));
    }
    
 // Public provider registration
    @PostMapping("/register")
    public ResponseEntity<ServiceProviderResponseDTO> registerProvider(
            @Valid @RequestBody ProviderRegistrationRequestDTO request) {

        ServiceProviderResponseDTO response =
        		userService.registerProvider(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}