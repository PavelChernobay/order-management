package org.example.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для регистрации нового пользователя.
 *
 * @param username       имя пользователя (логин: не может быть пустым и должен содержать от 3 до 10 символов)
 * @param password       пароль пользователя (пароль: не может быть пустым и должен содержать от 3 до 20 символов)
 * @param repeatPassword повторение пароля для подтверждения
 */
public record RegisterRequest(

        @NotBlank(message = "Username must not be null")
        @Size(min = 3, max = 10, message = "Username must be between 3 and 10 characters")
        String username,

        @NotBlank(message = "Password must not be null")
        @Size(min = 3, max = 20, message = "Password must be between 3 and 20 characters")
        String password,

        String repeatPassword
) {
}
