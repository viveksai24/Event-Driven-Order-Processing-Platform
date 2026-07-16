package com.example.inventory.kafka;

import com.example.events.InventoryReservedEvent;
import com.example.events.OrderCreatedEvent;
import com.example.inventory.entity.InventoryItem;
import com.example.inventory.entity.ProcessedEvent;
import com.example.inventory.repository.InventoryRepository;
import com.example.inventory.repository.ProcessedEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
public class OrderCreatedConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryEventPublisher inventoryEventPublisher;

    public OrderCreatedConsumer(ProcessedEventRepository processedEventRepository,
                                InventoryRepository inventoryRepository,
                                InventoryEventPublisher inventoryEventPublisher) {
        this.processedEventRepository = processedEventRepository;
        this.inventoryRepository = inventoryRepository;
        this.inventoryEventPublisher = inventoryEventPublisher;
    }

    @Transactional
    @KafkaListener(topics = "${topics.order-created}", groupId = "inventory-service", containerFactory = "orderCreatedKafkaListenerContainerFactory")
    public void onOrderCreated(OrderCreatedEvent event) {
        if (processedEventRepository.existsById(event.eventId())) {
            return;
        }

        InventoryItem item = inventoryRepository.findById(event.itemId())
                .orElseThrow(() -> new IllegalStateException("Inventory not found for item " + event.itemId()));

        if (item.getAvailableQuantity() < event.quantity()) {
            throw new IllegalStateException("Insufficient inventory for item " + event.itemId());
        }

        item.setAvailableQuantity(item.getAvailableQuantity() - event.quantity());
        inventoryRepository.save(item);
        processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
        inventoryEventPublisher.publish(new InventoryReservedEvent(
                UUID.randomUUID().toString(),
                event.orderId(),
                event.itemId(),
                event.quantity(),
                event.amount()));
    }
}
