package com.appointment.system.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.appointment.system.dto.ServiceOfferingRequestDTO;
import com.appointment.system.dto.ServiceOfferingResponseDTO;
import com.appointment.system.entity.ServiceOffering;
import com.appointment.system.entity.ServiceProvider;
import com.appointment.system.entity.User;
import com.appointment.system.repository.ServiceOfferingRepository;
import com.appointment.system.repository.ServiceProviderRepository;
import com.appointment.system.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ServiceOfferingService {

    private final ServiceOfferingRepository serviceRepository;
    private final ServiceProviderRepository providerRepository;
    private final UserRepository userRepository;

    public ServiceOfferingService(
            ServiceOfferingRepository serviceRepository,
            ServiceProviderRepository providerRepository,
            UserRepository userRepository) {

        this.serviceRepository = serviceRepository;
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
    }

    public List<ServiceOfferingResponseDTO> getAllServices() {

    	List<ServiceOffering> services = serviceRepository.findByActiveTrue();
        return services.stream()
                .map(service -> new ServiceOfferingResponseDTO(
                        service.getServiceId(),
                        service.getProvider().getProviderId(),
                        service.getServiceName(),
                        service.getDescription(),
                        service.getPrice(),
                        service.getDurationMinutes()
                ))
                .toList();
    }

    public ServiceOfferingResponseDTO createService(
            ServiceOfferingRequestDTO request) {

        ServiceProvider provider = providerRepository
                .findById(request.getProviderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service provider not found"
                ));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String currentEmail = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            User currentUser = userRepository.findByEmail(currentEmail)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Logged-in user not found"
                    ));

            if (!provider.getUser().getUserId()
                    .equals(currentUser.getUserId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You can create services only for your own provider profile"
                );
            }
        }

        ServiceOffering service = new ServiceOffering();

        service.setProvider(provider);
        service.setServiceName(request.getServiceName().trim());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDurationMinutes(request.getDurationMinutes());

        ServiceOffering savedService = serviceRepository.save(service);

        return new ServiceOfferingResponseDTO(
                savedService.getServiceId(),
                provider.getProviderId(),
                savedService.getServiceName(),
                savedService.getDescription(),
                savedService.getPrice(),
                savedService.getDurationMinutes()
        );
    }
    public ServiceOfferingResponseDTO getServiceById(Integer serviceId) {

        ServiceOffering service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service not found"));

        return new ServiceOfferingResponseDTO(
                service.getServiceId(),
                service.getProvider().getProviderId(),
                service.getServiceName(),
                service.getDescription(),
                service.getPrice(),
                service.getDurationMinutes()
        );
    }
    @Transactional
    public ServiceOfferingResponseDTO updateService(
            Integer serviceId,
            ServiceOfferingRequestDTO request) {

        // 1. Find the existing service
        ServiceOffering service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service not found"));

        // 2. Get the logged-in user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String currentEmail = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        User currentUser = null;

        if (!isAdmin) {
            currentUser = userRepository.findByEmail(currentEmail)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Logged-in user not found"));

            // 3. Check whether the service belongs to this provider
            if (!service.getProvider().getUser().getUserId()
                    .equals(currentUser.getUserId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You can update only your own services");
            }
        }

        // 4. Find the requested provider
        ServiceProvider provider = providerRepository.findById(request.getProviderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service provider not found"));

        // 5. Providers cannot transfer their service to another provider
        if (!isAdmin && !provider.getUser().getUserId()
                .equals(currentUser.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot assign a service to another provider");
        }

        // 6. Update service details
        service.setProvider(provider);
        service.setServiceName(request.getServiceName().trim());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDurationMinutes(request.getDurationMinutes());

        ServiceOffering updatedService = serviceRepository.save(service);

        // 7. Return updated details
        return new ServiceOfferingResponseDTO(
                updatedService.getServiceId(),
                updatedService.getProvider().getProviderId(),
                updatedService.getServiceName(),
                updatedService.getDescription(),
                updatedService.getPrice(),
                updatedService.getDurationMinutes()
        );
    }
    @Transactional
    public void deleteService(Integer serviceId) {

        ServiceOffering service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service not found"));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            User currentUser = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Logged-in user not found"));

            if (!service.getProvider().getUser().getUserId()
                    .equals(currentUser.getUserId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You can delete only your own services");
            }
        }

        service.setActive(false);
        serviceRepository.save(service);
    }
}