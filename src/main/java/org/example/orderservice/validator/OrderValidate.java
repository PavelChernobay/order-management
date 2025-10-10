package org.example.orderservice.validator;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.Order;
import org.example.orderservice.exception.OrderNotFoundException;
import org.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Валидатор для проверки существования заказов в системе.
 */
@Component
@RequiredArgsConstructor
public class OrderValidate {

    private final OrderRepository orderRepository;

    /**
     * Проверяет, существует ли заказ с указанным идентификатором.
     *
     * @param id идентификатор заказа
     * @return сущность {@link Order}, если заказ найден
     * @throws OrderNotFoundException если заказ с указанным идентификатором не найден
     */
    public Order checkOrderExistsById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(OrderNotFoundException::new);
    }

}
