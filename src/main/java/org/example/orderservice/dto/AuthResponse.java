package org.example.orderservice.dto;

/**
 * DTO для ответа при аутентификации.
 *
 * @param token        JWT-токен для авторизации
 * @param refreshToken токен для обновления авторизации
 * @param username     имя пользователя
 * @param role         роль пользователя
 */
public record AuthResponse(
        String token,
        String refreshToken,
        String username,
        String role
) {
}
