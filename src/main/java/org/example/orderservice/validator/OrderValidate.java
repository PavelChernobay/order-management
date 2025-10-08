package org.example.orderservice.validator;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.entity.Order;
import org.example.orderservice.exception.OrderNotFoundException;
import org.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderValidate {

    private final OrderRepository orderRepository;

    public Order checkOrderExistsById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(OrderNotFoundException::new);
    }

    public void checkExistsById(UUID id) {
        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException();
        }
    }
}
