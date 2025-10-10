package org.example.orderservice.service;

import org.example.orderservice.dto.AuthResponse;
import org.example.orderservice.dto.LoginRequest;
import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;

/**
 * Сервис для аутентификации и регистрации пользователей.
 */
public interface AuthService {

    /**
     * Регистрирует нового пользователя.
     *
     * @param registerRequest DTO {@link RegisterRequest} с данными для регистрации (имя пользователя, пароль)
     * @return DTO {@link UserResponse} с информацией о созданном пользователе
     */
    UserResponse register(RegisterRequest registerRequest);

    /**
     * Выполняет вход пользователя в систему.
     *
     * @param loginRequest DTO {@link LoginRequest} с данными для входа (имя пользователя и пароль)
     * @return DTO {@link AuthResponse} с JWT-токеном и токеном обновления
     */
    AuthResponse login(LoginRequest loginRequest);

    /**
     * Обновляет JWT-токен по refresh-токену.
     *
     * @param refreshToken токен обновления
     * @return DTO {@link AuthResponse} с новым JWT-токеном и refresh-токеном
     */
    AuthResponse refresh(String refreshToken);

}
