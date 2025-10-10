package org.example.orderservice.service;

import org.example.orderservice.dto.RegisterRequest;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.entity.User;
import org.springframework.data.domain.Page;

import java.util.UUID;

/**
 * Сервис для работы с пользователями.
 */
public interface UserService {

    /**
     * Создает нового пользователя.
     *
     * @param registerRequest DTO {@link RegisterRequest} с данными для регистрации пользователя
     * @return DTO {@link UserResponse} с информацией о созданном пользователе
     */
    UserResponse createUser(RegisterRequest registerRequest);

    /**
     * Возвращает страницу всех пользователей.
     *
     * @param page      номер страницы
     * @param size      количество пользователей на странице
     * @param sortBy    поле для сортировки
     * @param ascending направление сортировки
     * @return страница DTO {@link UserResponse} с пользователями
     */
    Page<UserResponse> getAllUsers(int page, int size, String sortBy, boolean ascending);

    /**
     * Удаляет пользователя по идентификатору.
     *
     * @param id идентификатор пользователя
     */
    void deleteUserById(UUID id);

    /**
     * Получает текущего пользователя.
     *
     * @return сущность {@link User} текущего пользователя
     */
    User getCurrentUser();

    /**
     * Получает информацию о текущем пользователе.
     *
     * @return DTO {@link UserResponse} с данными текущего пользователя
     */
    UserResponse getInfoCurrentUser();

    /**
     * Получает информацию о пользователе по имени пользователя.
     *
     * @param username имя пользователя
     * @return DTO {@link UserResponse} с данными пользователя
     */
    UserResponse getByUsername(String username);
}
