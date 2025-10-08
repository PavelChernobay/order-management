package org.example.orderservice.dto;

import org.example.orderservice.entity.Role;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        Role role) {
}
