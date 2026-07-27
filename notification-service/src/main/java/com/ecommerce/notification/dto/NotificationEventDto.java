package com.ecommerce.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEventDto {

    private String orderNumber;
    private String recipient;
    private String subject;
    private String message;
    private String type; // ORDER_CONFIRMED, ORDER_FAILED
}
