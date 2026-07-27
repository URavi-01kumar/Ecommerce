package com.ecommerce.notification.listener;

import com.ecommerce.notification.dto.NotificationEventDto;
import com.ecommerce.notification.entity.NotificationLog;
import com.ecommerce.notification.repository.NotificationLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationKafkaListenerTest {

    @Mock
    private NotificationLogRepository repository;

    @InjectMocks
    private NotificationKafkaListener listener;

    @Test
    void consumeNotificationEvent_ShouldSaveLog_WhenEventReceived() {
        NotificationEventDto event = NotificationEventDto.builder()
                .orderNumber("ORD-9001")
                .recipient("john@example.com")
                .subject("Order Placed")
                .message("Your order has been created")
                .type("ORDER_CONFIRMED")
                .build();

        listener.consumeNotificationEvent(event);

        verify(repository, times(1)).save(any(NotificationLog.class));
    }
}
