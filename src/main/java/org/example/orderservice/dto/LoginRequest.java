package org.example.orderservice.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO для запроса аутентификации пользователя.
 *
 * @param username имя пользователя (не должно быть пустым)
 * @param password пароль пользователя (не должно быть пустым)
 */
public record LoginRequest (

        @NotBlank(message = "Username must not be blank")
        String username,

        @NotBlank(message = "Password must not be blank")
        String password
) {
}
