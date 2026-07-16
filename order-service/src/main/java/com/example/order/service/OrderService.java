package com.example.order.service;

import com.example.events.OrderCreatedEvent;
import com.example.events.OrderStatus;
import com.example.order.dto.CreateOrderRequest;
import com.example.order.entity.OrderEntity;
import com.example.order.kafka.OrderEventPublisher;
import com.example.order.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(OrderRepository orderRepository, OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    public OrderEntity createOrder(CreateOrderRequest request) {
        OrderEntity entity = new OrderEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setCustomerId(request.customerId());
        entity.setItemId(request.itemId());
        entity.setQuantity(request.quantity());
        entity.setAmount(request.amount());
        entity.setStatus(OrderStatus.CREATED);

        OrderEntity saved = orderRepository.save(entity);
        orderEventPublisher.publish(new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                saved.getId(),
                saved.getCustomerId(),
                saved.getItemId(),
                saved.getQuantity(),
                saved.getAmount()));
        return saved;
    }

    public Optional<OrderEntity> getOrderById(String orderId) {
        return orderRepository.findById(orderId);
    }
}
