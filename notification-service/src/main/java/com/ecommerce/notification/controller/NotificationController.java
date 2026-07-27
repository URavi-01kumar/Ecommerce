package com.ecommerce.notification.controller;

import com.ecommerce.notification.entity.NotificationLog;
import com.ecommerce.notification.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationLogRepository repository;

    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<List<NotificationLog>> getNotificationsByOrder(@PathVariable("orderNumber") String orderNumber) {
        List<NotificationLog> logs = repository.findByOrderNumber(orderNumber);
        return ResponseEntity.ok(logs);
    }
}
