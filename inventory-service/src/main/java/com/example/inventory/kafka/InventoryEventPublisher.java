package com.example.inventory.kafka;

import com.example.events.InventoryReservedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventPublisher {

    private final KafkaTemplate<String, InventoryReservedEvent> kafkaTemplate;
    private final String topic;

    public InventoryEventPublisher(KafkaTemplate<String, InventoryReservedEvent> kafkaTemplate,
                                   @Value("${topics.inventory-reserved}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(InventoryReservedEvent event) {
        kafkaTemplate.send(topic, event.orderId(), event);
    }
}
