package com.appointment.system.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.appointment.system.dto.AvailabilityRequestDTO;
import com.appointment.system.dto.AvailabilityResponseDTO;
import com.appointment.system.service.AvailabilityService;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    // CREATE AVAILABILITY
    @PostMapping
    public ResponseEntity<AvailabilityResponseDTO> createAvailability(
            @Valid @RequestBody AvailabilityRequestDTO request) {

        AvailabilityResponseDTO response =
                availabilityService.createAvailability(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // UPDATE AVAILABILITY
    @PutMapping("/{availabilityId}")
    public ResponseEntity<AvailabilityResponseDTO> updateAvailability(
            @PathVariable Integer availabilityId,
            @Valid @RequestBody AvailabilityRequestDTO request) {

        AvailabilityResponseDTO response =
                availabilityService.updateAvailability(
                        availabilityId, request);

        return ResponseEntity.ok(response);
    }

    // DELETE AVAILABILITY
    @DeleteMapping("/{availabilityId}")
    public ResponseEntity<Void> deleteAvailability(
            @PathVariable Integer availabilityId) {

        availabilityService.deleteAvailability(availabilityId);

        return ResponseEntity.noContent().build();
    }

    // GET AVAILABLE SLOTS FOR A PROVIDER ON A DATE
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<AvailabilityResponseDTO>> getAvailableSlots(
            @PathVariable Integer providerId,
            @RequestParam LocalDate date) {

        List<AvailabilityResponseDTO> slots =
                availabilityService.getAvailableSlots(providerId, date);

        return ResponseEntity.ok(slots);
    }

    // GET ALL AVAILABILITY
    @GetMapping
    public ResponseEntity<List<AvailabilityResponseDTO>> getAllAvailability() {

        return ResponseEntity.ok(
                availabilityService.getAllAvailability());
    }
}