package com.appointment.system.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.appointment.system.dto.AvailabilityRequestDTO;
import com.appointment.system.dto.AvailabilityResponseDTO;
import com.appointment.system.entity.Availability;
import com.appointment.system.entity.ServiceProvider;
import com.appointment.system.entity.User;
import com.appointment.system.repository.AppointmentRepository;
import com.appointment.system.repository.AvailabilityRepository;
import com.appointment.system.repository.ServiceProviderRepository;
import com.appointment.system.repository.UserRepository;

@Service
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public AvailabilityService(
            AvailabilityRepository availabilityRepository,
            ServiceProviderRepository serviceProviderRepository,
            AppointmentRepository appointmentRepository,
            UserRepository userRepository) {

        this.availabilityRepository = availabilityRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    // GET ALL AVAILABILITY
    public List<AvailabilityResponseDTO> getAllAvailability() {

        List<Availability> availabilityList =
                availabilityRepository.findAll();

        return availabilityList.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // GET AVAILABLE SLOTS
    public List<AvailabilityResponseDTO> getAvailableSlots(
            Integer providerId, LocalDate date) {

        serviceProviderRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider not found"));

        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot search availability for past dates");
        }

        List<Availability> slots =
                availabilityRepository.findAvailableSlots(providerId, date);

        LocalDateTime now = LocalDateTime.now();

        return slots.stream()
                .filter(slot -> {
                    LocalDateTime slotStart = LocalDateTime.of(
                            slot.getAvailableDate(),
                            slot.getStartTime());

                    return slotStart.isAfter(now);
                })
                .map(this::convertToDTO)
                .toList();
    }

    // CREATE AVAILABILITY
    @Transactional
    public AvailabilityResponseDTO createAvailability(
            AvailabilityRequestDTO request) {

        ServiceProvider provider = serviceProviderRepository
                .findById(request.getProviderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider not found"));

        // Verify provider ownership
        validateProviderAccess(provider.getProviderId());

        // Validate time range
        validateTimeRange(
                request.getStartTime(),
                request.getEndTime());

        // Reject past dates
        validateFutureAvailability(
                request.getAvailableDate(),
                request.getStartTime(),
                "Cannot create availability for past time slots");

        // Check overlapping slots
        boolean overlap = availabilityRepository
                .existsByProvider_ProviderIdAndAvailableDateAndStartTimeLessThanAndEndTimeGreaterThan(
                        provider.getProviderId(),
                        request.getAvailableDate(),
                        request.getEndTime(),
                        request.getStartTime());

        if (overlap) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This availability slot overlaps with an existing slot");
        }

        Availability availability = new Availability();

        availability.setProvider(provider);
        availability.setAvailableDate(request.getAvailableDate());
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());

        Availability savedAvailability =
                availabilityRepository.save(availability);

        return convertToDTO(savedAvailability);
    }

    // UPDATE AVAILABILITY
    @Transactional
    public AvailabilityResponseDTO updateAvailability(
            Integer availabilityId,
            AvailabilityRequestDTO request) {

        Availability availability = availabilityRepository
                .findById(availabilityId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Availability not found"));

        // Verify ownership of existing availability
        validateProviderAccess(
                availability.getProvider().getProviderId());

        // Validate time range
        validateTimeRange(
                request.getStartTime(),
                request.getEndTime());

        // Reject past dates and times
        validateFutureAvailability(
                request.getAvailableDate(),
                request.getStartTime(),
                "Cannot update availability to a past time slot");

        // Verify provider exists
        ServiceProvider provider = serviceProviderRepository
                .findById(request.getProviderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider not found"));

        // Prevent changing provider
        if (!availability.getProvider().getProviderId()
                .equals(provider.getProviderId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot change the provider of an availability slot");
        }

        // Prevent updating booked or completed slots
        boolean booked = appointmentRepository
                .existsByAvailability_AvailabilityIdAndStatusNot(
                        availabilityId, "CANCELLED");

        if (booked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot update an availability slot with an existing appointment");
        }

        // Check overlapping slots
        boolean overlap = availabilityRepository
                .existsByProvider_ProviderIdAndAvailableDateAndStartTimeLessThanAndEndTimeGreaterThanAndAvailabilityIdNot(
                        provider.getProviderId(),
                        request.getAvailableDate(),
                        request.getEndTime(),
                        request.getStartTime(),
                        availabilityId);

        if (overlap) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Updated availability overlaps with another slot");
        }

        availability.setAvailableDate(request.getAvailableDate());
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());

        Availability updated =
                availabilityRepository.save(availability);

        return convertToDTO(updated);
    }

    // DELETE AVAILABILITY
    @Transactional
    public void deleteAvailability(Integer availabilityId) {

        Availability availability = availabilityRepository
                .findById(availabilityId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Availability not found"));

        // Verify ownership
        validateProviderAccess(
                availability.getProvider().getProviderId());

        // Check existing appointments
        boolean booked = appointmentRepository
                .existsByAvailability_AvailabilityIdAndStatusNot(
                        availabilityId, "CANCELLED");

        if (booked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete availability with an active appointment");
        }

        availabilityRepository.delete(availability);
    }

    // VALIDATE PROVIDER OWNERSHIP
    private void validateProviderAccess(Integer providerId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        String email = authentication.getName();

        User loggedInUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"));

        ServiceProvider requestedProvider =
                serviceProviderRepository.findById(providerId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Provider not found"));

        if (!"PROVIDER".equals(requestedProvider.getUser().getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a provider");
        }

        // Admin can manage any provider
        if ("ADMIN".equals(loggedInUser.getRole())) {
            return;
        }

        // Provider can manage only their own availability
        if (!"PROVIDER".equals(loggedInUser.getRole())
                || !requestedProvider.getUser().getUserId()
                        .equals(loggedInUser.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to manage this provider's availability");
        }
    }

    // VALIDATE TIME RANGE
    private void validateTimeRange(
            java.time.LocalTime startTime,
            java.time.LocalTime endTime) {

        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time");
        }
    }

    // VALIDATE FUTURE DATE AND TIME
    private void validateFutureAvailability(
            LocalDate date,
            java.time.LocalTime startTime,
            String errorMessage) {

        if (date.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot create or update availability for past dates");
        }

        LocalDateTime slotStart =
                LocalDateTime.of(date, startTime);

        if (slotStart.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    errorMessage);
        }
    }

    // CONVERT ENTITY TO DTO
    private AvailabilityResponseDTO convertToDTO(
            Availability availability) {

        return new AvailabilityResponseDTO(
                availability.getAvailabilityId(),
                availability.getProvider().getProviderId(),
                availability.getAvailableDate(),
                availability.getStartTime(),
                availability.getEndTime());
    }
}