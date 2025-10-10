package org.example.orderservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.dto.OrderRequest;
import org.example.orderservice.dto.OrderResponse;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.Status;
import org.example.orderservice.entity.User;
import org.example.orderservice.mapper.OrderMapper;
import org.example.orderservice.repository.OrderRepository;
import org.example.orderservice.service.OrderService;
import org.example.orderservice.service.UserService;
import org.example.orderservice.validator.OrderValidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final UserService userService;
    private final OrderValidate orderValidate;

    @PreAuthorize("hasRole('ADMIN') or @orderSecurity.isOwner(#orderId)")
    @Override
    public void deleteOrderById(UUID orderId) {
        orderValidate.checkOrderExistsById(orderId);
        orderRepository.deleteById(orderId);
    }

    @Transactional
    @Override
    public OrderResponse updateStatusOrder(UUID orderId, String status) {
        Order order = orderValidate.checkOrderExistsById(orderId);
        Status updateStatus = Status.valueOf(status);
        order.setStatus(updateStatus);

        return orderMapper.orderToResponseOrder(orderRepository.save(order));
    }

    @Transactional
    @Override
    public OrderResponse createOrder(OrderRequest orderRequest) {
        User user = userService.getCurrentUser();

        Order order = new Order();
        order.setDescription(orderRequest.description());
        order.setUser(user);
        order.setStatus(Status.CREATED);

        return orderMapper.orderToResponseOrder(orderRepository.saveAndFlush(order));
    }

    @Override
    public Page<OrderResponse> getAllOrdersCurrentUser(int page, int size, String sortBy, boolean ascending) {
        Pageable pageable = getPageable(page, size, sortBy, ascending);
        Page<Order> pageOrders = orderRepository.findAllByUserId(
                userService.getCurrentUser().getId(), pageable);

        return getOrderResponses(pageOrders, pageable);
    }

    @Override
    public Page<OrderResponse> getAllOrders(int page, int size, String sortBy, boolean ascending) {
        Pageable pageable = getPageable(page, size, sortBy, ascending);
        Page<Order> all = orderRepository.findAll(pageable);

        return getOrderResponses(all, pageable);
    }

    private Pageable getPageable(int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ?
                Sort.by(sortBy).ascending() :
                Sort.by(sortBy).descending();

        return PageRequest.of(page, size, sort);
    }

    private PageImpl<OrderResponse> getOrderResponses(Page<Order> pageOrders, Pageable pageable) {
        List<OrderResponse> orderResponses = orderMapper.ordersToResponseOrders(pageOrders.getContent());

        return new PageImpl<>(orderResponses, pageable, pageOrders.getTotalElements());
    }

}
