package org.example.orderservice.service;

import org.example.orderservice.dto.OrderRequest;
import org.example.orderservice.dto.OrderResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

/**
 * Сервис для работы с заказами.
 */
public interface OrderService {

    /**
     * Удаляет заказ по идентификатору.
     *
     * @param id идентификатор заказа
     */
    void deleteOrderById(UUID id);

    /**
     * Обновляет статус заказа.
     *
     * @param id     идентификатор заказа
     * @param status новый статус заказа
     * @return DTO {@link OrderResponse} с обновленными данными заказа
     */
    OrderResponse updateStatusOrder(UUID id, String status);

    /**
     * Создает новый заказ.
     *
     * @param orderRequest DTO {@link OrderRequest} с данными для создания заказа
     * @return DTO {@link OrderResponse} с информацией о созданном заказе
     */
    OrderResponse createOrder(OrderRequest orderRequest);

    /**
     * Возвращает страницу заказов текущего пользователя.
     *
     * @param page      номер страницы
     * @param size      количество заказов на странице
     * @param sortBy    поле для сортировки
     * @param ascending направление сортировки
     * @return страница DTO {@link OrderResponse} с заказами текущего пользователя
     */
    Page<OrderResponse> getAllOrdersCurrentUser(int page, int size, String sortBy, boolean ascending);

    /**
     * Возвращает страницу всех заказов.
     *
     * @param page      номер страницы
     * @param size      количество заказов на странице
     * @param sortBy    поле для сортировки
     * @param ascending направление сортировки
     * @return страница DTO {@link OrderResponse} со всеми заказами
     */
    Page<OrderResponse> getAllOrders(int page, int size, String sortBy, boolean ascending);

}
