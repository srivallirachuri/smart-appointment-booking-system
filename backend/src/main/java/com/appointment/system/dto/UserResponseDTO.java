package com.appointment.system.dto;

public class UserResponseDTO {

    private Integer userId;
    private String name;
    private String email;
    private String role;
    private boolean active;

    public UserResponseDTO(
            Integer userId,
            String name,
            String email,
            String role,
            boolean active) {

        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.active = active;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }
}