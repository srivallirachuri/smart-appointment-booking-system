package com.appointment.system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.appointment.system.dto.UserRequestDTO;
import com.appointment.system.dto.UserResponseDTO;
import com.appointment.system.dto.UpdateUserRequestDTO;
import com.appointment.system.service.UserService;
import com.appointment.system.dto.UpdateUserRoleRequestDTO;


@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // View all users
    @GetMapping
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // Register customer
    @PostMapping
    public ResponseEntity<UserResponseDTO> registerUser(
            @Valid @RequestBody UserRequestDTO request) {

        UserResponseDTO response =
                userService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // View user by ID
    @GetMapping("/{userId}")
    public UserResponseDTO getUserById(
            @PathVariable Integer userId) {

        return userService.getUserById(userId);
    }

    // Update user
    @PutMapping("/{userId}")
    public UserResponseDTO updateUser(
            @PathVariable Integer userId,
            @Valid @RequestBody UpdateUserRequestDTO request) {

        return userService.updateUser(userId, request);
    }

    // Deactivate user
    @PutMapping("/{userId}/deactivate")
    public UserResponseDTO deactivateUser(
            @PathVariable Integer userId) {

        return userService.deactivateUser(userId);
    }

    // Reactivate user
    @PutMapping("/{userId}/activate")
    public UserResponseDTO activateUser(
            @PathVariable Integer userId) {

        return userService.activateUser(userId);
    }
 // Update user role - Admin only
    @PutMapping("/{userId}/role")
    public UserResponseDTO updateUserRole(
            @PathVariable Integer userId,
            @Valid @RequestBody UpdateUserRoleRequestDTO request) {

        return userService.updateUserRole(userId, request);
    }
}