package com.appointment.system.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.appointment.system.dto.ServiceProviderRequestDTO;
import com.appointment.system.dto.ServiceProviderResponseDTO;
import com.appointment.system.entity.ServiceCategory;
import com.appointment.system.entity.ServiceProvider;
import com.appointment.system.entity.User;
import com.appointment.system.repository.ServiceCategoryRepository;
import com.appointment.system.repository.ServiceProviderRepository;
import com.appointment.system.repository.UserRepository;

@Service
public class ServiceProviderService {

    private final ServiceProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final ServiceCategoryRepository categoryRepository;

    public ServiceProviderService(
            ServiceProviderRepository providerRepository,
            UserRepository userRepository,
            ServiceCategoryRepository categoryRepository) {

        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get all providers
    public List<ServiceProviderResponseDTO> getAllProviders() {

        return providerRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get provider by ID
    public ServiceProviderResponseDTO getProviderById(Integer providerId) {

        ServiceProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service provider not found"));

        return convertToDTO(provider);
    }

    // Create provider
    public ServiceProviderResponseDTO createProvider(
            ServiceProviderRequestDTO request) {

        // 1. Find user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        // 2. Check whether user is active
        if (!user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot create provider profile for an inactive user");
        }

        // 3. Check user role
        if (!"PROVIDER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User must have PROVIDER role");
        }

        // 4. Check duplicate provider profile
        if (providerRepository.existsByUser_UserId(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Provider profile already exists for this user");
        }

        // 5. Find category
        ServiceCategory category = categoryRepository.findById(
                request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service category not found"));

        // 6. Create provider
        ServiceProvider provider = new ServiceProvider();

        provider.setUser(user);
        provider.setCategory(category);
        provider.setExperience(request.getExperience());

        // 7. Save provider
        ServiceProvider savedProvider = providerRepository.save(provider);

        return convertToDTO(savedProvider);
    }

    // Convert Entity to DTO
    private ServiceProviderResponseDTO convertToDTO(ServiceProvider provider) {

        return new ServiceProviderResponseDTO(
                provider.getProviderId(),
                provider.getUser().getUserId(),
                provider.getUser().getName(),
                provider.getUser().getEmail(),
                provider.getCategory().getCategoryId(),
                provider.getCategory().getCategoryName(),
                provider.getExperience()
        );
    }
}