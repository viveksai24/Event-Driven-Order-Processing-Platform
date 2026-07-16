package com.example.order.service;

import com.example.common.model.OrderStatus;
import com.example.order.dto.CreateOrderRequest;
import com.example.order.entity.OrderEntity;
import com.example.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrderStoresOrderWithCreatedStatus() {
        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(invocation -> {
            OrderEntity entity = invocation.getArgument(0);
            entity.setStatus(OrderStatus.CREATED);
            return entity;
        });

        OrderEntity order = orderService.createOrder(new CreateOrderRequest("SKU-1", 2, BigDecimal.valueOf(100)));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.getProductCode()).isEqualTo("SKU-1");
    }
}
