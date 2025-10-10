package org.example.orderservice.exception;

/**
 * Исключение, выбрасываемое, когда заказ не найден в системе.
 * <p>
 * Может использоваться как с предопределенным сообщением.
 */
public class OrderNotFoundException extends RuntimeException {

    /**
     * Конструктор по умолчанию с предопределенным сообщением.
     */
    public OrderNotFoundException() {
        super("Order not found");
    }
}
