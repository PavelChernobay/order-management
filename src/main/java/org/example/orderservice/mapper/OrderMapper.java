package org.example.orderservice.mapper;

import org.example.orderservice.dto.OrderResponse;
import org.example.orderservice.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "createdAt", target = "createdAt")
    OrderResponse orderToResponseOrder(Order order);

    List<OrderResponse> ordersToResponseOrders(List<Order> orders);
}
