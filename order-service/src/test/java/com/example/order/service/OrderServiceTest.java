package com.example.order.service;

import com.example.events.OrderStatus;
import com.example.order.dto.CreateOrderRequest;
import com.example.order.entity.OrderEntity;
import com.example.order.kafka.OrderEventPublisher;
import com.example.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldCreateOrderAndPublishEvent() {
        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest("customer-1", "item-1", 2, BigDecimal.valueOf(49.99));
        OrderEntity created = orderService.createOrder(request);

        assertThat(created.getId()).isNotBlank();
        assertThat(created.getStatus()).isEqualTo(OrderStatus.CREATED);
        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderRepository, times(1)).save(captor.capture());
        verify(orderEventPublisher, times(1)).publish(any());
        assertThat(captor.getValue().getCustomerId()).isEqualTo("customer-1");
    }
}
