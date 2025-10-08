package org.example.orderservice.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {
}
