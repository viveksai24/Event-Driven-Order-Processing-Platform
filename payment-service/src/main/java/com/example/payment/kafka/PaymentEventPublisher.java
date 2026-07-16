package com.example.payment.kafka;

import com.example.events.PaymentProcessedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventPublisher {

    private final KafkaTemplate<String, PaymentProcessedEvent> kafkaTemplate;
    private final String topic;

    public PaymentEventPublisher(KafkaTemplate<String, PaymentProcessedEvent> kafkaTemplate,
                                 @Value("${topics.payment-processed}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(PaymentProcessedEvent event) {
        kafkaTemplate.send(topic, event.orderId(), event);
    }
}
