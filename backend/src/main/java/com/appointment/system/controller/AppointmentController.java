package com.appointment.system.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.appointment.system.dto.AppointmentResponseDTO;
import com.appointment.system.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.appointment.system.dto.AppointmentRequestDTO;
import com.appointment.system.entity.Appointment;
import com.appointment.system.dto.ProviderDashboardResponseDTO;
import jakarta.validation.Valid;
import com.appointment.system.dto.CustomerDashboardResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public List<AppointmentResponseDTO> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }
    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> bookAppointment(
            @Valid @RequestBody AppointmentRequestDTO request) {

        AppointmentResponseDTO response =
                appointmentService.bookAppointment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PutMapping("/{appointmentId}/cancel")
    public ResponseEntity<AppointmentResponseDTO> cancelAppointment(
            @PathVariable Integer appointmentId) {

        AppointmentResponseDTO response =
                appointmentService.cancelAppointment(appointmentId);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByCustomer(
            @PathVariable Integer customerId) {

        List<AppointmentResponseDTO> appointments =
                appointmentService.getAppointmentsByCustomer(customerId);

        return ResponseEntity.ok(appointments);
    }
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByProvider(
            @PathVariable Integer providerId) {

        List<AppointmentResponseDTO> appointments =
                appointmentService.getAppointmentsByProvider(providerId);

        return ResponseEntity.ok(appointments);
    }
    @PutMapping("/{appointmentId}/complete")
    public ResponseEntity<AppointmentResponseDTO> completeAppointment(
            @PathVariable Integer appointmentId) {

        AppointmentResponseDTO response =
                appointmentService.completeAppointment(appointmentId);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/provider/{providerId}/filter")
    public ResponseEntity<List<AppointmentResponseDTO>> getProviderAppointmentsByDateAndStatus(
            @PathVariable Integer providerId,
            @RequestParam LocalDate date,
            @RequestParam String status) {

        List<AppointmentResponseDTO> appointments =
                appointmentService.getProviderAppointmentsByDateAndStatus(
                        providerId, date, status);

        return ResponseEntity.ok(appointments);
    }
    @GetMapping("/provider/{providerId}/dashboard")
    public ResponseEntity<ProviderDashboardResponseDTO> getProviderDashboard(
            @PathVariable Integer providerId) {

        ProviderDashboardResponseDTO response =
                appointmentService.getProviderDashboard(providerId);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/customer/{customerId}/dashboard")
    public ResponseEntity<CustomerDashboardResponseDTO> getCustomerDashboard(
            @PathVariable Integer customerId) {

        CustomerDashboardResponseDTO response =
                appointmentService.getCustomerDashboard(customerId);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/customer/{customerId}/filter")
    public ResponseEntity<List<AppointmentResponseDTO>> getCustomerAppointmentsByStatusAndDate(
            @PathVariable Integer customerId,
            @RequestParam String status,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        List<AppointmentResponseDTO> appointments =
                appointmentService.getCustomerAppointmentsByStatusAndDate(
                        customerId, status, startDate, endDate);

        return ResponseEntity.ok(appointments);
    }
 // Get customer appointments with pagination and sorting
    @GetMapping("/customer/{customerId}/paginated")
    public ResponseEntity<Page<AppointmentResponseDTO>> getCustomerAppointmentsPaginated(

            @PathVariable Integer customerId,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "5") int size,

            @RequestParam(defaultValue = "appointmentId") String sortBy,

            @RequestParam(defaultValue = "desc") String direction) {

        // 1. Validate page number
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative");
        }

        // 2. Validate page size
        if (size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 50");
        }

        // 3. Validate sorting direction
        if (!"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc");
        }
     // 4. Validate sorting field
        if (!sortBy.equals("appointmentId")
                && !sortBy.equals("status")
                && !sortBy.equals("bookedAt")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field. Allowed fields: appointmentId, status, bookedAt");
        }
        // 4. Create sorting configuration
        Sort sort = "asc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        // 5. Create pageable object
        Pageable pageable = PageRequest.of(page, size, sort);

        // 6. Retrieve paginated appointments
        Page<AppointmentResponseDTO> appointments =
                appointmentService.getCustomerAppointmentsPaginated(
                        customerId, pageable);

        return ResponseEntity.ok(appointments);
    }
}