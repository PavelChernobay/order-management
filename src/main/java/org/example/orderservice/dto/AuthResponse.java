package org.example.orderservice.dto;

public record AuthResponse(
        String token,
        String refreshToken,
        String username,
        String role
) {
}
