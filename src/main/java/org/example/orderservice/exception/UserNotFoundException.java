package org.example.orderservice.exception;

/**
 * Исключение, выбрасываемое, когда пользователь с указанным идентификатором не найден.
 * <p>
 * Используется при попытке получить информацию о пользователе по ID,
 * которого нет в базе данных.
 */
public class UserNotFoundException extends RuntimeException {

    /**
     * Конструктор по умолчанию с предопределенным сообщением.
     */
    public UserNotFoundException() {
        super("User not found");
    }

}
