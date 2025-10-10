package org.example.orderservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.dto.UserResponse;
import org.example.orderservice.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Контроллер для работы с пользователями.
 * Предоставляет возможности просмотра пользователей, удаления и получения информации о текущем пользователе.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Получение всех пользователей с пагинацией и сортировкой.
     *
     * @param page      номер страницы (по умолчанию 0)
     * @param size      количество элементов на странице (по умолчанию 10)
     * @param sortBy    поле для сортировки (по умолчанию "username")
     * @param ascending направление сортировки (по умолчанию true)
     * @return {@link Page} пользователей в виде {@link UserResponse}
     */
    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending
    ) {
        return ResponseEntity.ok(userService.getAllUsers(page, size, sortBy, ascending));
    }

    /**
     * Удаление пользователя по идентификатору.
     *
     * @param id уникальный идентификатор пользователя
     * @return пустой ответ с кодом 204 (No Content)
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Получение информации о текущем авторизованном пользователе.
     *
     * @return {@link UserResponse} с данными текущего пользователя
     */
    @GetMapping("/auth/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        return ResponseEntity.ok(userService.getInfoCurrentUser());
    }

}
