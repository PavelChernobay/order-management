package org.example.orderservice.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO для ответа по заказу.
 *
 * @param id          уникальный идентификатор заказа
 * @param userId      идентификатор пользователя, создавшего заказ
 * @param description описание заказа
 * @param status      текущий статус заказа
 * @param createdAt   дата и время создания заказа
 */
@Builder
public record OrderResponse(
        UUID id,
        UUID userId,
        String description,
        String status,
        LocalDateTime createdAt
) {
}
