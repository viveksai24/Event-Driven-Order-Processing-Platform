package com.example.payment.kafka;

import com.example.events.InventoryReservedEvent;
import com.example.events.PaymentProcessedEvent;
import com.example.payment.entity.ProcessedEvent;
import com.example.payment.repository.ProcessedEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class InventoryReservedConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final PaymentEventPublisher paymentEventPublisher;

    public InventoryReservedConsumer(ProcessedEventRepository processedEventRepository,
                                     PaymentEventPublisher paymentEventPublisher) {
        this.processedEventRepository = processedEventRepository;
        this.paymentEventPublisher = paymentEventPublisher;
    }

    @KafkaListener(topics = "${topics.inventory-reserved}", groupId = "payment-service", containerFactory = "inventoryReservedKafkaListenerContainerFactory")
    public void onInventoryReserved(InventoryReservedEvent event) {
        if (processedEventRepository.existsById(event.eventId())) {
            return;
        }

        processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
        paymentEventPublisher.publish(new PaymentProcessedEvent(
                UUID.randomUUID().toString(),
                event.orderId(),
                "payment-" + event.orderId(),
                true));
    }
}
