package com.ecommerce.notification.listener;

import com.ecommerce.notification.dto.NotificationEventDto;
import com.ecommerce.notification.entity.NotificationLog;
import com.ecommerce.notification.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationKafkaListener {

    private final NotificationLogRepository repository;

    @KafkaListener(topics = "notification-events", groupId = "notification-group")
    public void consumeNotificationEvent(NotificationEventDto event) {
        System.out.println("Processing Notification for Order: " + event.getOrderNumber() + " [" + event.getType() + "]");

        NotificationLog log = NotificationLog.builder()
                .orderNumber(event.getOrderNumber())
                .recipient(event.getRecipient() != null ? event.getRecipient() : "customer@example.com")
                .subject(event.getSubject() != null ? event.getSubject() : "Order Notification - " + event.getOrderNumber())
                .message(event.getMessage())
                .status("SENT")
                .build();

        repository.save(log);
    }
}
