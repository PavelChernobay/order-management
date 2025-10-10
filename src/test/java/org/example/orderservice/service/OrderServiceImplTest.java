package org.example.orderservice.service;

import org.example.orderservice.dto.OrderRequest;
import org.example.orderservice.dto.OrderResponse;
import org.example.orderservice.entity.Order;
import org.example.orderservice.entity.Status;
import org.example.orderservice.entity.User;
import org.example.orderservice.exception.OrderNotFoundException;
import org.example.orderservice.mapper.OrderMapper;
import org.example.orderservice.repository.OrderRepository;
import org.example.orderservice.service.impl.OrderServiceImpl;
import org.example.orderservice.validator.OrderValidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    private static final UUID ID = UUID.randomUUID();
    private static final String ORDER_NOT_FOUND = "Order not found";
    private static final Status STATUS_IN_PROGRESS = Status.IN_PROGRESS;
    private static final Status STATUS_CREATED = Status.CREATED;
    private static final String NEW_ORDER = "new order";

    private Order order;
    private OrderResponse orderResponseUpdateStatus;
    private OrderResponse orderResponse;
    private User user;
    private OrderRequest orderRequest;
    private int page;
    private int size;
    private String sortBy;
    private Page<Order> orderPage;
    private List<OrderResponse> ordersResponses;
    private Pageable pageable;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderValidate orderValidate;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private OrderServiceImpl orderServiceImpl;

    @BeforeEach
    void setUp() {
        order = Order.builder()
                .status(STATUS_CREATED)
                .build();
        orderResponseUpdateStatus = OrderResponse.builder()
                .status(STATUS_IN_PROGRESS.toString())
                .build();
        orderResponse = OrderResponse.builder()
                .status(Status.CREATED.toString())
                .description(NEW_ORDER)
                .build();
        OrderResponse orderResponse2 = OrderResponse.builder()
                .build();
        user = User.builder().build();
        orderRequest = OrderRequest.builder().build();
        page = 0;
        size = 2;
        sortBy = "createdAt";
        Order order2 = Order.builder()
                .status(STATUS_CREATED)
                .build();
        orderPage = new PageImpl<>(List.of(order, order2));
        ordersResponses = List.of(orderResponse, orderResponse2);
        pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
    }

    @Test
    void testDeleteOrderByIdSuccess() {
        when(orderValidate.checkOrderExistsById(ID)).thenReturn(order);

        orderServiceImpl.deleteOrderById(ID);

        verify(orderValidate, times(1)).checkOrderExistsById(ID);
        verify(orderRepository, times(1)).deleteById(ID);
    }

    @Test
    void testDeleteOrderByIdFailed() {
        doThrow(new OrderNotFoundException()).when(orderValidate).checkOrderExistsById(ID);

        OrderNotFoundException exception = assertThrows(OrderNotFoundException.class,
                () -> orderServiceImpl.deleteOrderById(ID));

        assertEquals(ORDER_NOT_FOUND, exception.getMessage());

        verify(orderValidate, times(1)).checkOrderExistsById(ID);
        verify(orderRepository, never()).deleteById(ID);
    }

    @Test
    void testUpdateStatusOrderSuccess() {
        Order updateOrder = Order.builder().status(STATUS_IN_PROGRESS).build();
        when(orderValidate.checkOrderExistsById(ID)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(updateOrder);
        when(orderMapper.orderToResponseOrder(updateOrder)).thenReturn(orderResponseUpdateStatus);

        OrderResponse result = orderServiceImpl.updateStatusOrder(ID, STATUS_IN_PROGRESS.toString());

        assertEquals(orderResponseUpdateStatus.status(), result.status());

        verify(orderValidate, times(1)).checkOrderExistsById(ID);
        verify(orderRepository, times(1)).save(order);
        verify(orderMapper, times(1)).orderToResponseOrder(order);
    }

    @Test
    void testUpdateStatusOrderFailed() {
        doThrow(new OrderNotFoundException()).when(orderValidate).checkOrderExistsById(ID);

        OrderNotFoundException exception = assertThrows(OrderNotFoundException.class,
                () -> orderServiceImpl.updateStatusOrder(ID, STATUS_IN_PROGRESS.toString()));

        assertEquals(ORDER_NOT_FOUND, exception.getMessage());


        verify(orderValidate, times(1)).checkOrderExistsById(ID);
        verify(orderRepository, never()).save(order);
        verify(orderMapper, never()).orderToResponseOrder(order);
    }

    @Test
    void testCreateOrderSuccess() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(orderRepository.saveAndFlush(any())).thenReturn(order);
        when(orderMapper.orderToResponseOrder(order)).thenReturn(orderResponse);

        OrderResponse result = orderServiceImpl.createOrder(orderRequest);

        assertEquals(orderResponse.status(), result.status());
        assertEquals(orderResponse.description(), result.description());

        verify(userService, times(1)).getCurrentUser();
        verify(orderRepository, times(1)).saveAndFlush(any());
        verify(orderMapper, times(1)).orderToResponseOrder(order);
    }

    @Test
    void testGetAllOrdersCurrentUserSuccess() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findAllByUserId(user.getId(), pageable)).thenReturn(orderPage);
        when(orderMapper.ordersToResponseOrders(anyList())).thenReturn(ordersResponses);

        Page<OrderResponse> result = orderServiceImpl.getAllOrdersCurrentUser(page, size, sortBy, true);

        assertEquals(ordersResponses.size(), result.getTotalElements());
        assertEquals(page, result.getPageable().getPageNumber());
        assertEquals(size, result.getPageable().getPageSize());

        verify(userService, times(1)).getCurrentUser();
        verify(orderRepository, times(1)).findAllByUserId(user.getId(), pageable);
        verify(orderMapper, times(1)).ordersToResponseOrders(anyList());
    }

    @Test
    void getAllOrders() {
        when(orderRepository.findAll(pageable)).thenReturn(orderPage);
        when(orderMapper.ordersToResponseOrders(anyList())).thenReturn(ordersResponses);

        Page<OrderResponse> result = orderServiceImpl.getAllOrders(page, size, sortBy, true);

        assertEquals(ordersResponses.size(), result.getTotalElements());
        assertEquals(page, result.getPageable().getPageNumber());
        assertEquals(size, result.getPageable().getPageSize());

        verify(orderRepository, times(1)).findAll(pageable);
        verify(orderMapper, times(1)).ordersToResponseOrders(anyList());
    }
}