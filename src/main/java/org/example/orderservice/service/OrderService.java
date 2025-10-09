package org.example.orderservice.service;

import org.example.orderservice.dto.OrderRequest;
import org.example.orderservice.dto.OrderResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface OrderService {

    void deleteOrderById(UUID id);

    OrderResponse updateStatusOrder(UUID id, String status);

    OrderResponse createOrder(OrderRequest orderRequest);

    Page<OrderResponse> getAllOrdersCurrentUser(int page, int size, String sortBy, boolean ascending);

    Page<OrderResponse> getAllOrders(int page, int size, String sortBy, boolean ascending);

}
