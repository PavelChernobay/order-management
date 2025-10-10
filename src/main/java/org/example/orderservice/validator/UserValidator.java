package org.example.orderservice.validator;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.User;
import org.example.orderservice.exception.UserAlreadyExistsException;
import org.example.orderservice.exception.UserNotFoundException;
import org.example.orderservice.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Валидатор для проверки существования или отсутствия пользователей в системе.
 */
@Component
@RequiredArgsConstructor
public class UserValidator {

    private final UserRepository userRepository;

    /**
     * Проверяет, что пользователь с указанным именем пользователя не существует.
     *
     * @param username имя пользователя
     * @throws UserAlreadyExistsException если пользователь с таким именем уже существует
     */
    public void checkUserNotExistsByUsername(String username) {
        userRepository.findByUsername(username)
                .ifPresent(user -> {
                    throw new UserAlreadyExistsException();
                });

    }

    /**
     * Проверяет, что пользователь с указанным идентификатором существует.
     *
     * @param id идентификатор пользователя
     * @throws UserNotFoundException если пользователь с таким идентификатором не найден
     */
    public void checkUserExistsById(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException();
        }
    }

    /**
     * Проверяет, что пользователь с указанным именем пользователя существует и возвращает его.
     *
     * @param username имя пользователя
     * @return объект пользователя {@link User}
     * @throws UserNotFoundException если пользователь с таким именем не найден
     */
    public User checkUserExistsByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
    }
}
