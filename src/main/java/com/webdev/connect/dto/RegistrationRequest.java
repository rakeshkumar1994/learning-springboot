package com.webdev.connect.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "RegistrationRequest",
        description = "Payload for registering a new user"
)
public class RegistrationRequest {

    @Schema(
            description = "Unique username chosen by the user",
            example = "rakesh_dev"
    )
    private String username;

    @Schema(
            description = "User's email address",
            example = "rakesh@example.com"
    )
    private String email;

    @Schema(
            description = "Password for the user account",
            example = "StrongPassword123!"
    )
    private String password;

    // Getters and setters
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "RegistrationRequest{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}