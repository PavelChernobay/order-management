package org.example.orderservice.exception;

/**
 * Исключение, выбрасываемое, когда пароли не совпадают.
 * <p>
 * Используется, например, при регистрации пользователя или смене пароля.
 */
public class PasswordsDoNotMatcherException extends RuntimeException {

    /**
     * Конструктор по умолчанию с предопределенным сообщением.
     */
    public PasswordsDoNotMatcherException() {
        super("Password do no match");
    }

}
