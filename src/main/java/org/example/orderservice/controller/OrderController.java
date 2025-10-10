package org.example.orderservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.orderservice.dto.OrderRequest;
import org.example.orderservice.dto.OrderResponse;
import org.example.orderservice.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Контроллер для управления заказами пользователей.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Создает новый заказ.
     *
     * @param order DTO {@link OrderRequest} с данными заказа
     * @return {@link OrderResponse} с данными созданного заказа
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest order) {
        return ResponseEntity.ok(orderService.createOrder(order));
    }

    /**
     * Получает постраничный список заказов текущего пользователя.
     *
     * @param page номер страницы (по умолчанию 0)
     * @param size количество элементов на странице (по умолчанию 10)
     * @param sortBy поле для сортировки (по умолчанию "createdAt")
     * @param ascending направление сортировки (true — по возрастанию, по умолчанию)
     * @return постраничный список {@link OrderResponse}
     */
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrdersCurrentUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending
    ) {
        return ResponseEntity.ok(
                orderService.getAllOrdersCurrentUser(page, size, sortBy, ascending));
    }

    /**
     * Получает постраничный список всех заказов (только для администратора).
     *
     * @param page номер страницы (по умолчанию 0)
     * @param size количество элементов на странице (по умолчанию 10)
     * @param sortBy поле для сортировки (по умолчанию "createdAt")
     * @param ascending направление сортировки (true — по возрастанию, по умолчанию)
     * @return постраничный список {@link OrderResponse}
     */
    @GetMapping("/all")
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "true") boolean ascending
    ) {
        return ResponseEntity.ok(orderService.getAllOrders(page, size, sortBy, ascending));
    }

    /**
     * Обновляет статус существующего заказа.
     *
     * @param id идентификатор заказа
     * @param status новый статус заказа
     * @return {@link OrderResponse} с обновленным статусом
     */
    @PutMapping("/{id}")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable UUID id,
                                                           @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateStatusOrder(id, status));
    }

    /**
     * Удаляет заказ по идентификатору.
     *
     * @param id идентификатор заказа
     * @return пустой ответ со статусом 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
        orderService.deleteOrderById(id);
        return ResponseEntity.noContent().build();
    }
}
