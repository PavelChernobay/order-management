package org.example.orderservice.dto;

import org.example.orderservice.entity.Role;

import java.util.UUID;

/**
 * DTO для ответа с информацией о пользователе.
 *
 * @param id       уникальный идентификатор пользователя
 * @param username имя пользователя
 * @param role     роль пользователя
 */
public record UserResponse(
        UUID id,
        String username,
        Role role) {
}
