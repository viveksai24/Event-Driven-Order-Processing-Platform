package com.example.order.messaging;

import com.example.common.events.InventoryFailedEvent;
import com.example.common.events.InventoryReservedEvent;
import com.example.common.events.PaymentCompletedEvent;
import com.example.common.events.PaymentFailedEvent;
import com.example.common.model.OrderStatus;
import com.example.order.config.TopicNames;
import com.example.order.entity.ProcessedEventEntity;
import com.example.order.repository.ProcessedEventRepository;
import com.example.order.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderStatusConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final OrderService orderService;

    public OrderStatusConsumer(ProcessedEventRepository processedEventRepository, OrderService orderService) {
        this.processedEventRepository = processedEventRepository;
        this.orderService = orderService;
    }

    @KafkaListener(topics = TopicNames.INVENTORY_RESERVED, groupId = "order-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onInventoryReserved(InventoryReservedEvent event) {
        if (isDuplicate(event.eventId())) {
            return;
        }
        orderService.updateStatus(event.orderId(), OrderStatus.INVENTORY_RESERVED);
        markProcessed(event.eventId());
    }

    @KafkaListener(topics = TopicNames.INVENTORY_FAILED, groupId = "order-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onInventoryFailed(InventoryFailedEvent event) {
        if (isDuplicate(event.eventId())) {
            return;
        }
        orderService.updateStatus(event.orderId(), OrderStatus.FAILED);
        markProcessed(event.eventId());
    }

    @KafkaListener(topics = TopicNames.PAYMENT_COMPLETED, groupId = "order-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        if (isDuplicate(event.eventId())) {
            return;
        }
        orderService.updateStatus(event.orderId(), OrderStatus.PAYMENT_COMPLETED);
        markProcessed(event.eventId());
    }

    @KafkaListener(topics = TopicNames.PAYMENT_FAILED, groupId = "order-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onPaymentFailed(PaymentFailedEvent event) {
        if (isDuplicate(event.eventId())) {
            return;
        }
        orderService.updateStatus(event.orderId(), OrderStatus.FAILED);
        markProcessed(event.eventId());
    }

    private boolean isDuplicate(String eventId) {
        return processedEventRepository.existsByEventId(eventId);
    }

    private void markProcessed(String eventId) {
        processedEventRepository.save(new ProcessedEventEntity(eventId));
    }
}
