package org.example.orderservice.exception;

/**
 * Исключение, выбрасываемое, когда пользователь с указанным именем уже существует.
 * <p>
 * Используется при регистрации нового пользователя.
 */
public class UserAlreadyExistsException extends RuntimeException {

    /**
     * Конструктор по умолчанию с предопределенным сообщением.
     */
    public UserAlreadyExistsException() {
        super("User already exists");
    }
}
