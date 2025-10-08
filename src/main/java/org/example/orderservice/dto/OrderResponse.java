package org.example.orderservice.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record OrderResponse(
        UUID id,
        UUID userId,
        String description,
        String status,
        LocalDateTime createdAt
) {
}
