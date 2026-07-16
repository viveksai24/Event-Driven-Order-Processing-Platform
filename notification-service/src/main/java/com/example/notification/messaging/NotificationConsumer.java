package com.example.notification.messaging;

import com.example.common.events.InventoryFailedEvent;
import com.example.common.events.PaymentCompletedEvent;
import com.example.common.events.PaymentFailedEvent;
import com.example.notification.config.TopicNames;
import com.example.notification.entity.ProcessedEventEntity;
import com.example.notification.repository.ProcessedEventRepository;
import com.example.notification.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final ProcessedEventRepository processedEventRepository;

    public NotificationConsumer(NotificationService notificationService,
                                ProcessedEventRepository processedEventRepository) {
        this.notificationService = notificationService;
        this.processedEventRepository = processedEventRepository;
    }

    @KafkaListener(topics = TopicNames.PAYMENT_COMPLETED, groupId = "notification-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;
        }
        notificationService.notifyOrder(event.orderId(), "Payment completed for order " + event.orderId());
        processedEventRepository.save(new ProcessedEventEntity(event.eventId()));
    }

    @KafkaListener(topics = TopicNames.PAYMENT_FAILED, groupId = "notification-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onPaymentFailed(PaymentFailedEvent event) {
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;
        }
        notificationService.notifyOrder(event.orderId(), "Payment failed for order " + event.orderId() + ": " + event.reason());
        processedEventRepository.save(new ProcessedEventEntity(event.eventId()));
    }

    @KafkaListener(topics = TopicNames.INVENTORY_FAILED, groupId = "notification-service")
    @RetryableTopic(attempts = "3", dltTopicSuffix = ".DLT", topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @Transactional
    public void onInventoryFailed(InventoryFailedEvent event) {
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;
        }
        notificationService.notifyOrder(event.orderId(), "Inventory failed for order " + event.orderId() + ": " + event.reason());
        processedEventRepository.save(new ProcessedEventEntity(event.eventId()));
    }
}
