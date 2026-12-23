package com.appointment.system.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.appointment.system.entity.User;
import com.appointment.system.dto.UserResponseDTO;
import com.appointment.system.dto.UserRequestDTO;
import com.appointment.system.dto.UpdateUserRequestDTO;
import com.appointment.system.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import com.appointment.system.dto.UpdateUserRoleRequestDTO;
import com.appointment.system.dto.ProviderRegistrationRequestDTO;
import com.appointment.system.dto.ServiceProviderRequestDTO;
import com.appointment.system.dto.ServiceProviderResponseDTO;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final ServiceProviderService providerService;
    
	public UserService(
	        UserRepository userRepository,
	        PasswordEncoder passwordEncoder,
	        ServiceProviderService providerService) {

	    this.userRepository = userRepository;
	    this.passwordEncoder = passwordEncoder;
	    this.providerService = providerService;
	}

    // View all users
    public List<UserResponseDTO> getAllUsers() {

        List<User> users = userRepository.findAll();

        List<UserResponseDTO> response = new ArrayList<>();

        for (User user : users) {
            response.add(convertToDTO(user));
        }

        return response;
    }

    // Register customer
    public UserResponseDTO registerUser(UserRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole("CUSTOMER");
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return convertToDTO(savedUser);
    }

    // View user by ID
    public UserResponseDTO getUserById(Integer userId) {

        User user = findUser(userId);

        return convertToDTO(user);
    }

    // Update user
    public UserResponseDTO updateUser(
            Integer userId,
            UpdateUserRequestDTO request) {

        User user = findUser(userId);

        String email = request.getEmail().trim().toLowerCase();

        if (!user.getEmail().equalsIgnoreCase(email)) {

            if (userRepository.existsByEmail(email)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already registered"
                );
            }
        }

        user.setName(request.getName().trim());
        user.setEmail(email);

        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }

    // Deactivate account
    @Transactional
    public UserResponseDTO deactivateUser(Integer userId) {

        User user = findUser(userId);

        // Prevent an admin from deactivating their own account
        String currentEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        if (user.getRole().equals("ADMIN")
                && user.getEmail().equalsIgnoreCase(currentEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot deactivate your own admin account"
            );
        }

        // Prevent deactivation of the last active admin
        if (user.getRole().equals("ADMIN") && user.isActive()) {

            long activeAdminCount =
                    userRepository.countByRoleAndActiveTrue("ADMIN");

            if (activeAdminCount <= 1) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot deactivate the last active admin account"
                );
            }
        }

        if (!user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already deactivated"
            );
        }

        user.setActive(false);

        return convertToDTO(user);
    }

    // Find user or return 404
    private User findUser(Integer userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );
    }

    // Convert entity into response DTO
    private UserResponseDTO convertToDTO(User user) {

        return new UserResponseDTO(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive()
        );
    }
    @Transactional
    public UserResponseDTO updateUserRole(
            Integer userId,
            UpdateUserRoleRequestDTO request) {

        User user = findUser(userId);

        String newRole = request.getRole().trim().toUpperCase();
        String oldRole = user.getRole();

        // No change required
        if (oldRole.equals(newRole)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User already has this role"
            );
        }

        // Prevent demotion of the last active admin
        if (oldRole.equals("ADMIN")
                && newRole.equals("CUSTOMER")
                || oldRole.equals("ADMIN")
                && newRole.equals("PROVIDER")) {

            if (user.isActive()) {
                long activeAdminCount =
                        userRepository.countByRoleAndActiveTrue("ADMIN");

                if (activeAdminCount <= 1) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Cannot change the role of the last active admin"
                    );
                }
            }
        }

        user.setRole(newRole);

        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }
    @Transactional
    public UserResponseDTO activateUser(Integer userId) {

        User user = findUser(userId);

        if (user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already active"
            );
        }

        user.setActive(true);

        return convertToDTO(user);
    }
    
 // Register service provider
    @Transactional
    public ServiceProviderResponseDTO registerProvider(
            ProviderRegistrationRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase();

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered");
        }

        // Create provider user account
        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRole("PROVIDER");
        user.setActive(true);

        // Save user
        User savedUser = userRepository.save(user);

        // Prepare provider profile request
        ServiceProviderRequestDTO providerRequest =
                new ServiceProviderRequestDTO();

        providerRequest.setUserId(savedUser.getUserId());
        providerRequest.setCategoryId(request.getCategoryId());
        providerRequest.setExperience(request.getExperience());

        // Create provider profile
        return providerService.createProvider(providerRequest);
    }
}