package org.example.orderservice.security;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.User;
import org.example.orderservice.repository.OrderRepository;
import org.example.orderservice.service.UserService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("orderSecurity")
@RequiredArgsConstructor
public class OrderSecurity {

    private final OrderRepository orderRepository;
    private final UserService userService;

    public boolean isOwner(UUID orderId) {
        User currentUser = userService.getCurrentUser();

        return orderRepository.findUserIdByOrderId(orderId)
                .map(userId -> userId.equals(currentUser.getId()))
                .orElse(false);
    }
}
