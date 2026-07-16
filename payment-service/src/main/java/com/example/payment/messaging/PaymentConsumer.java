package com.example.payment.messaging;

import com.example.common.events.InventoryReservedEvent;
import com.example.common.events.PaymentCompletedEvent;
import com.example.common.events.PaymentFailedEvent;
import com.example.payment.config.TopicNames;
import com.example.payment.entity.ProcessedEventEntity;
import com.example.payment.repository.ProcessedEventRepository;
import com.example.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class PaymentConsumer {

    private final PaymentService paymentService;
    private final ProcessedEventRepository processedEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentConsumer(PaymentService paymentService,
                           ProcessedEventRepository processedEventRepository,
                           KafkaTemplate<String, Object> kafkaTemplate) {
        this.paymentService = paymentService;
        this.processedEventRepository = processedEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = TopicNames.INVENTORY_RESERVED, groupId = "payment-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onInventoryReserved(InventoryReservedEvent event) {
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;
        }

        boolean success = paymentService.processPayment(event.orderId(), event.amount());
        if (success) {
            kafkaTemplate.send(
                    TopicNames.PAYMENT_COMPLETED,
                    String.valueOf(event.orderId()),
                    new PaymentCompletedEvent(UUID.randomUUID().toString(), event.orderId(), event.amount())
            );
        } else {
            kafkaTemplate.send(
                    TopicNames.PAYMENT_FAILED,
                    String.valueOf(event.orderId()),
                    new PaymentFailedEvent(UUID.randomUUID().toString(), event.orderId(), "Payment declined")
            );
        }

        processedEventRepository.save(new ProcessedEventEntity(event.eventId()));
    }
}
