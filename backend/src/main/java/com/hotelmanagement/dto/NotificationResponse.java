package com.hotelmanagement.dto;

import com.hotelmanagement.notification.NotificationChannel;

import java.time.LocalDateTime;

public record NotificationResponse(
        boolean success,
        NotificationChannel channel,
        Long guestId,
        String recipient,
        String message,
        String note,
        LocalDateTime sentAt
) {
}
