package org.example.orderservice.security;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.User;
import org.example.orderservice.repository.OrderRepository;
import org.example.orderservice.service.UserService;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Компонент для проверки безопасности операций с заказами.
 */
@Component("orderSecurity")
@RequiredArgsConstructor
public class OrderSecurity {

    private final OrderRepository orderRepository;
    private final UserService userService;

    /**
     * Проверяет, является ли текущий пользователь владельцем заказа с указанным идентификатором.
     *
     * @param orderId идентификатор заказа
     * @return {@code true}, если текущий пользователь владелец заказа; {@code false} иначе
     */
    public boolean isOwner(UUID orderId) {
        User currentUser = userService.getCurrentUser();

        return orderRepository.findUserIdByOrderId(orderId)
                .map(userId -> userId.equals(currentUser.getId()))
                .orElse(false);
    }
}
