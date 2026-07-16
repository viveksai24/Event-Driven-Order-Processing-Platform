package com.example.notification.service;

import com.example.notification.entity.NotificationEntity;
import com.example.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notifyOrder(Long orderId, String message) {
        NotificationEntity notification = new NotificationEntity();
        notification.setOrderId(orderId);
        notification.setChannel("EMAIL");
        notification.setMessage(message);
        notificationRepository.save(notification);
    }
}
