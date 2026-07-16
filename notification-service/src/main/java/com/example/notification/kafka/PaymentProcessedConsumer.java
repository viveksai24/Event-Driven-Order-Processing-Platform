package com.example.notification.kafka;

import com.example.events.PaymentProcessedEvent;
import com.example.notification.entity.NotificationLog;
import com.example.notification.entity.ProcessedEvent;
import com.example.notification.repository.NotificationLogRepository;
import com.example.notification.repository.ProcessedEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class PaymentProcessedConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final NotificationLogRepository notificationLogRepository;

    public PaymentProcessedConsumer(ProcessedEventRepository processedEventRepository,
                                    NotificationLogRepository notificationLogRepository) {
        this.processedEventRepository = processedEventRepository;
        this.notificationLogRepository = notificationLogRepository;
    }

    @KafkaListener(topics = "${topics.payment-processed}", groupId = "notification-service", containerFactory = "paymentProcessedKafkaListenerContainerFactory")
    public void onPaymentProcessed(PaymentProcessedEvent event) {
        if (processedEventRepository.existsById(event.eventId())) {
            return;
        }

        processedEventRepository.save(new ProcessedEvent(event.eventId(), Instant.now()));
        NotificationLog notificationLog = new NotificationLog();
        notificationLog.setOrderId(event.orderId());
        notificationLog.setMessage("Order " + event.orderId() + " payment status: " + event.success());
        notificationLog.setCreatedAt(Instant.now());
        notificationLogRepository.save(notificationLog);
    }
}
