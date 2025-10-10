package org.example.orderservice.exception;

/**
 * Исключение, выбрасываемое при недействительном или просроченном refresh-токене.
 * <p>
 * Используется для обозначения необходимости повторной аутентификации пользователя.
 */
public class InvalidRefreshTokenException extends RuntimeException {

    /**
     * Конструктор по умолчанию с предопределенным сообщением.
     */
    public InvalidRefreshTokenException() {
        super("Invalid or expired refresh token. Please log in again.");
    }
}
