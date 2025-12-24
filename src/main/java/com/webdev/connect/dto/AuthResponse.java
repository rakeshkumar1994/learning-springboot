package com.webdev.connect.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs
) {}
