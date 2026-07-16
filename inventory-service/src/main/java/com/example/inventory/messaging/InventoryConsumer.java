package com.example.inventory.messaging;

import com.example.common.events.InventoryFailedEvent;
import com.example.common.events.InventoryReservedEvent;
import com.example.common.events.OrderCreatedEvent;
import com.example.inventory.config.TopicNames;
import com.example.inventory.entity.ProcessedEventEntity;
import com.example.inventory.repository.ProcessedEventRepository;
import com.example.inventory.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class InventoryConsumer {

    private final InventoryService inventoryService;
    private final ProcessedEventRepository processedEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public InventoryConsumer(InventoryService inventoryService,
                             ProcessedEventRepository processedEventRepository,
                             KafkaTemplate<String, Object> kafkaTemplate) {
        this.inventoryService = inventoryService;
        this.processedEventRepository = processedEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = TopicNames.ORDER_CREATED, groupId = "inventory-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onOrderCreated(OrderCreatedEvent event) {
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;
        }

        boolean reserved = inventoryService.reserve(event.productCode(), event.quantity());
        if (reserved) {
            InventoryReservedEvent reservedEvent = new InventoryReservedEvent(
                    UUID.randomUUID().toString(),
                    event.orderId(),
                    event.productCode(),
                    event.quantity(),
                    event.amount());
            kafkaTemplate.send(TopicNames.INVENTORY_RESERVED, String.valueOf(event.orderId()), reservedEvent);
        } else {
            InventoryFailedEvent failedEvent = new InventoryFailedEvent(
                    UUID.randomUUID().toString(),
                    event.orderId(),
                    "Insufficient inventory");
            kafkaTemplate.send(TopicNames.INVENTORY_FAILED, String.valueOf(event.orderId()), failedEvent);
        }

        processedEventRepository.save(new ProcessedEventEntity(event.eventId()));
    }
}
