package com.appointment.system.service;

import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.appointment.system.dto.AppointmentRequestDTO;
import com.appointment.system.dto.AppointmentResponseDTO;

import com.appointment.system.entity.Appointment;
import com.appointment.system.entity.User;
import com.appointment.system.entity.ServiceOffering;
import com.appointment.system.entity.Availability;

import com.appointment.system.repository.AppointmentRepository;
import com.appointment.system.repository.UserRepository;
import com.appointment.system.repository.ServiceOfferingRepository;
import com.appointment.system.repository.AvailabilityRepository;
import com.appointment.system.repository.ServiceProviderRepository;
import com.appointment.system.entity.ServiceProvider;
import com.appointment.system.dto.ProviderDashboardProjection;
import com.appointment.system.dto.ProviderDashboardResponseDTO;

import com.appointment.system.dto.CustomerDashboardProjection;
import com.appointment.system.dto.CustomerDashboardResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final ServiceOfferingRepository serviceOfferingRepository;
    private final AvailabilityRepository availabilityRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    @PersistenceContext
    private EntityManager entityManager;

    // Constructor
    public AppointmentService(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            ServiceOfferingRepository serviceOfferingRepository,
            AvailabilityRepository availabilityRepository,
            ServiceProviderRepository serviceProviderRepository) {

        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.serviceOfferingRepository = serviceOfferingRepository;
        this.availabilityRepository = availabilityRepository;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    // Book appointment
    @Transactional
    public AppointmentResponseDTO bookAppointment(
            AppointmentRequestDTO request) {

        // 1. Find customer
        User customer = userRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));
        validateCustomerAccess(request.getCustomerId());
        // 2. Check customer role
        if (!"CUSTOMER".equals(customer.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can book appointments");
        }

        // 3. Find service
        ServiceOffering service =
                serviceOfferingRepository.findById(request.getServiceId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Service not found"));
        
     // Check whether service is active
        if (!Boolean.TRUE.equals(service.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This service is currently unavailable for booking");
        }

        // 4. Find availability
        Availability availability =
                availabilityRepository.findById(request.getAvailabilityId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Availability not found"));

        // 5. Check provider relationship
        if (!service.getProvider().getProviderId()
                .equals(availability.getProvider().getProviderId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected availability does not belong to the service provider");
        }

        // 6. Check past date and time
        LocalDateTime now = LocalDateTime.now();

        if (availability.getAvailableDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot book appointments for past dates");
        }

        LocalDateTime slotStart = LocalDateTime.of(
                availability.getAvailableDate(),
                availability.getStartTime());

        if (slotStart.isBefore(now)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot book past time slots");
        }

        // 7. Check whether slot is already booked
        boolean slotBooked =
                appointmentRepository
                        .existsByAvailability_AvailabilityIdAndStatusNot(
                                availability.getAvailabilityId(),
                                "CANCELLED");

        if (slotBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This time slot is already booked");
        }

        // 8. Create appointment
        Appointment appointment = new Appointment();

        appointment.setCustomer(customer);
        appointment.setService(service);
        appointment.setAvailability(availability);
        appointment.setStatus("BOOKED");

     // 9. Save and refresh database-generated timestamp
        Appointment savedAppointment =
                appointmentRepository.saveAndFlush(appointment);

        entityManager.refresh(savedAppointment);

        
        return new AppointmentResponseDTO(
                savedAppointment.getAppointmentId(),
                savedAppointment.getCustomer().getUserId(),
                savedAppointment.getCustomer().getName(),
                savedAppointment.getService().getServiceId(),
                savedAppointment.getService().getServiceName(),
                savedAppointment.getAvailability().getProvider().getProviderId(),
                savedAppointment.getAvailability().getAvailableDate(),
                savedAppointment.getAvailability().getStartTime(),
                savedAppointment.getAvailability().getEndTime(),
                savedAppointment.getStatus(),
                savedAppointment.getBookedAt()
        );
    }
    
    @Transactional
    public AppointmentResponseDTO cancelAppointment(Integer appointmentId) {

        // 1. Find appointment
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Appointment not found"));
        validateCustomerAccess(appointment.getCustomer().getUserId());
        // 2. Check appointment status
        if (!"BOOKED".equals(appointment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only booked appointments can be cancelled");
        }

        // 3. Update status
        appointment.setStatus("CANCELLED");

        // 4. Save updated appointment
        Appointment cancelledAppointment =
                appointmentRepository.save(appointment);

        // 5. Return response
        return new AppointmentResponseDTO(
                cancelledAppointment.getAppointmentId(),
                cancelledAppointment.getCustomer().getUserId(),
                cancelledAppointment.getCustomer().getName(),
                cancelledAppointment.getService().getServiceId(),
                cancelledAppointment.getService().getServiceName(),
                cancelledAppointment.getAvailability().getProvider().getProviderId(),
                cancelledAppointment.getAvailability().getAvailableDate(),
                cancelledAppointment.getAvailability().getStartTime(),
                cancelledAppointment.getAvailability().getEndTime(),
                cancelledAppointment.getStatus(),
                cancelledAppointment.getBookedAt()
        );
    }

    // Get all appointments
    public List<AppointmentResponseDTO> getAllAppointments() {

        List<Appointment> appointments = appointmentRepository.findAll();

        return appointments.stream()
                .map(appointment -> new AppointmentResponseDTO(
                        appointment.getAppointmentId(),
                        appointment.getCustomer().getUserId(),
                        appointment.getCustomer().getName(),
                        appointment.getService().getServiceId(),
                        appointment.getService().getServiceName(),
                        appointment.getAvailability().getProvider().getProviderId(),
                        appointment.getAvailability().getAvailableDate(),
                        appointment.getAvailability().getStartTime(),
                        appointment.getAvailability().getEndTime(),
                        appointment.getStatus(),
                        appointment.getBookedAt()
                ))
                .toList();
    }
    public List<AppointmentResponseDTO> getAppointmentsByCustomer(Integer customerId) {

        validateCustomerAccess(customerId);

        List<Appointment> appointments =
                appointmentRepository.findByCustomer_UserId(customerId);

        return appointments.stream()
                .map(this::convertToDTO)
                .toList();
    }
    public List<AppointmentResponseDTO> getAppointmentsByProvider(Integer providerId) {
    	validateProviderAccess(providerId);
    	ServiceProvider provider = serviceProviderRepository.findById(providerId)
    	        .orElseThrow(() -> new ResponseStatusException(
    	                HttpStatus.NOT_FOUND, "Provider not found"));

    	if (!"PROVIDER".equals(provider.getUser().getRole())) {
    	    throw new ResponseStatusException(
    	            HttpStatus.FORBIDDEN,
    	            "Only providers can access provider appointment history");
    	}
        List<Appointment> appointments =
                appointmentRepository.findByService_Provider_ProviderId(providerId);

        return appointments.stream()
                .map(appointment -> new AppointmentResponseDTO(
                        appointment.getAppointmentId(),
                        appointment.getCustomer().getUserId(),
                        appointment.getCustomer().getName(),
                        appointment.getService().getServiceId(),
                        appointment.getService().getServiceName(),
                        appointment.getAvailability().getProvider().getProviderId(),
                        appointment.getAvailability().getAvailableDate(),
                        appointment.getAvailability().getStartTime(),
                        appointment.getAvailability().getEndTime(),
                        appointment.getStatus(),
                        appointment.getBookedAt()
                ))
                .toList();
    }
    @Transactional
    public AppointmentResponseDTO completeAppointment(Integer appointmentId) {

        // 1. Find appointment
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"));
        validateProviderAccess(
                appointment.getService().getProvider().getProviderId()
        );
        // 2. Check current status
        if (!appointment.getStatus().equals("BOOKED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only booked appointments can be completed");
        }

        // 3. Change status
        appointment.setStatus("COMPLETED");

        // 4. Save updated appointment
        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        // 5. Return response DTO
        return new AppointmentResponseDTO(
                updatedAppointment.getAppointmentId(),
                updatedAppointment.getCustomer().getUserId(),
                updatedAppointment.getCustomer().getName(),
                updatedAppointment.getService().getServiceId(),
                updatedAppointment.getService().getServiceName(),
                updatedAppointment.getAvailability().getProvider().getProviderId(),
                updatedAppointment.getAvailability().getAvailableDate(),
                updatedAppointment.getAvailability().getStartTime(),
                updatedAppointment.getAvailability().getEndTime(),
                updatedAppointment.getStatus(),
                updatedAppointment.getBookedAt()
        );
    }
    public List<AppointmentResponseDTO> getProviderAppointmentsByDateAndStatus(
            Integer providerId, LocalDate date, String status) {
    	validateProviderAccess(providerId);
        // 1. Check whether provider exists
        ServiceProvider provider = serviceProviderRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider not found"));

        // 2. Verify provider role
        if (!provider.getUser().getRole().equals("PROVIDER")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a provider");
        }

        // 3. Validate appointment status
        if (!status.equals("BOOKED")
                && !status.equals("CANCELLED")
                && !status.equals("COMPLETED")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid appointment status");
        }

        // 4. Retrieve filtered appointments
        List<Appointment> appointments =
                appointmentRepository
                        .findByService_Provider_ProviderIdAndAvailability_AvailableDateAndStatus(
                                providerId, date, status);

        // 5. Convert entities into response DTOs
        return appointments.stream()
                .map(appointment -> new AppointmentResponseDTO(
                        appointment.getAppointmentId(),
                        appointment.getCustomer().getUserId(),
                        appointment.getCustomer().getName(),
                        appointment.getService().getServiceId(),
                        appointment.getService().getServiceName(),
                        appointment.getAvailability().getProvider().getProviderId(),
                        appointment.getAvailability().getAvailableDate(),
                        appointment.getAvailability().getStartTime(),
                        appointment.getAvailability().getEndTime(),
                        appointment.getStatus(),
                        appointment.getBookedAt()
                ))
                .toList();
    }
    public ProviderDashboardResponseDTO getProviderDashboard(
            Integer providerId) {
    	validateProviderAccess(providerId);
        // 1. Check whether provider exists
        ServiceProvider provider = serviceProviderRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provider not found"));

        // 2. Verify provider role
        if (!provider.getUser().getRole().equals("PROVIDER")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a provider");

        }

        // 3. Retrieve dashboard statistics
        ProviderDashboardProjection dashboard =
                appointmentRepository.getProviderDashboard(providerId);

        // 4. Convert projection into response DTO
        return new ProviderDashboardResponseDTO(
                dashboard.getTotalAppointments(),
                dashboard.getBookedAppointments(),
                dashboard.getCompletedAppointments(),
                dashboard.getCancelledAppointments(),
                dashboard.getTodayAppointments()
        );
    }
    public CustomerDashboardResponseDTO getCustomerDashboard(
            Integer customerId) {
    	validateCustomerAccess(customerId);

        // 1. Check whether customer exists
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"));

        // 2. Verify customer role
        if (!"CUSTOMER".equals(customer.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a customer");
        }

        // 3. Retrieve dashboard statistics
        CustomerDashboardProjection dashboard =
                appointmentRepository.getCustomerDashboard(customerId);

        // 4. Convert projection into response DTO
        return new CustomerDashboardResponseDTO(
                dashboard.getTotalAppointments(),
                dashboard.getUpcomingAppointments(),
                dashboard.getCompletedAppointments(),
                dashboard.getCancelledAppointments()
        );
    }
    public List<AppointmentResponseDTO> getCustomerAppointmentsByStatusAndDate(
            Integer customerId,
            String status,
            LocalDate startDate,
            LocalDate endDate) {
    	validateCustomerAccess(customerId);
        // 1. Check whether customer exists
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"));

        // 2. Verify customer role
        if (!"CUSTOMER".equals(customer.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access appointment history");
        }

        // 3. Validate status
        if (!"BOOKED".equals(status)
                && !"CANCELLED".equals(status)
                && !"COMPLETED".equals(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid appointment status");
        }

        // 4. Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be after end date");
        }

        // 5. Retrieve filtered appointments
        List<Appointment> appointments =
                appointmentRepository
                        .findByCustomer_UserIdAndStatusAndAvailability_AvailableDateBetween(
                                customerId, status, startDate, endDate);

        // 6. Convert entities into response DTOs
        return appointments.stream()
                .map(appointment -> new AppointmentResponseDTO(
                        appointment.getAppointmentId(),
                        appointment.getCustomer().getUserId(),
                        appointment.getCustomer().getName(),
                        appointment.getService().getServiceId(),
                        appointment.getService().getServiceName(),
                        appointment.getAvailability().getProvider().getProviderId(),
                        appointment.getAvailability().getAvailableDate(),
                        appointment.getAvailability().getStartTime(),
                        appointment.getAvailability().getEndTime(),
                        appointment.getStatus(),
                        appointment.getBookedAt()
                ))
                .toList();
    }
 // Get customer appointments with pagination
    public Page<AppointmentResponseDTO> getCustomerAppointmentsPaginated(
            Integer customerId,
            Pageable pageable) {
    	validateCustomerAccess(customerId);
        // 1. Check whether customer exists
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"));

        // 2. Verify customer role
        if (!"CUSTOMER".equals(customer.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access appointment history");
        }

        // 3. Retrieve paginated appointments
        Page<Appointment> appointments =
                appointmentRepository.findByCustomer_UserId(
                        customerId, pageable);

        // 4. Convert entities into response DTOs
        return appointments.map(appointment ->
                new AppointmentResponseDTO(
                        appointment.getAppointmentId(),
                        appointment.getCustomer().getUserId(),
                        appointment.getCustomer().getName(),
                        appointment.getService().getServiceId(),
                        appointment.getService().getServiceName(),
                        appointment.getAvailability().getProvider().getProviderId(),
                        appointment.getAvailability().getAvailableDate(),
                        appointment.getAvailability().getStartTime(),
                        appointment.getAvailability().getEndTime(),
                        appointment.getStatus(),
                        appointment.getBookedAt()
                )
        );
    }
    private void validateCustomerAccess(Integer customerId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        String email = authentication.getName();

        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"
                ));

        User requestedCustomer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        if (!"CUSTOMER".equals(requestedCustomer.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a customer"
            );
        }

        if ("ADMIN".equals(loggedInUser.getRole())) {
            return;
        }

        if (!"CUSTOMER".equals(loggedInUser.getRole())
                || !loggedInUser.getUserId().equals(customerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this customer's appointments"
            );
        }
    }
    private void validateProviderAccess(Integer providerId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        ServiceProvider requestedProvider =
                serviceProviderRepository.findById(providerId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Provider not found"));

        if (!"PROVIDER".equals(requestedProvider.getUser().getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "User is not a provider");
        }

        if ("ADMIN".equals(loggedInUser.getRole())) {
            return;
        }

        if (!"PROVIDER".equals(loggedInUser.getRole())
                || !requestedProvider.getUser().getUserId()
                        .equals(loggedInUser.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this provider's data");
        }
    }
    
    private AppointmentResponseDTO convertToDTO(Appointment appointment) {

        return new AppointmentResponseDTO(
                appointment.getAppointmentId(),
                appointment.getCustomer().getUserId(),
                appointment.getCustomer().getName(),
                appointment.getService().getServiceId(),
                appointment.getService().getServiceName(),
                appointment.getAvailability().getProvider().getProviderId(),
                appointment.getAvailability().getAvailableDate(),
                appointment.getAvailability().getStartTime(),
                appointment.getAvailability().getEndTime(),
                appointment.getStatus(),
                appointment.getBookedAt()
        );
    }
}