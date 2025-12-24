package com.webdev.connect.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "LoginRequest",
        description = "Payload for user login containing email and password"
)
public class LoginRequest {

    @Schema(
            description = "Registered email address of the user",
            example = "rakesh@example.com"
    )
    private String email;

    @Schema(
            description = "Password associated with the user account",
            example = "StrongPassword123!"
    )
    private String password;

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
}