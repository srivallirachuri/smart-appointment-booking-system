package com.appointment.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateUserRoleRequestDTO {

    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "CUSTOMER|PROVIDER|ADMIN",
        message = "Role must be CUSTOMER, PROVIDER, or ADMIN"
    )
    private String role;

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}