package com.appointment.system.dto;



public class LoginResponseDTO {

    private String token;
    private String tokenType;
    private Long expiresIn;

    private Integer userId;
    private String name;
    private String email;
    private String role;

    public LoginResponseDTO(
            String token,
            String tokenType,
            Long expiresIn,
            Integer userId,
            String name,
            String email,
            String role) {

        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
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
}