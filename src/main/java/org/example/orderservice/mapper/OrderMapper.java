package org.example.orderservice.mapper;

import org.example.orderservice.dto.OrderResponse;
import org.example.orderservice.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper для преобразования сущностей заказов.
 */
@Mapper(componentModel = "spring")
public interface OrderMapper {

    /**
     * Преобразует сущность Order в DTO.
     *
     * @param order {@link Order} сущность заказа
     * @return DTO {@link OrderResponse} заказа
     */
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "createdAt", target = "createdAt")
    OrderResponse orderToResponseOrder(Order order);

    /**
     * Преобразует список сущностей Order в список DTO.
     *
     * @param orders {@link Order} список сущностей заказов
     * @return список DTO заказов {@link OrderResponse}
     */
    List<OrderResponse> ordersToResponseOrders(List<Order> orders);
}
