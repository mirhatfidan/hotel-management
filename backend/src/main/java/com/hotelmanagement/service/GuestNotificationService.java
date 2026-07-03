package com.hotelmanagement.service;

import com.hotelmanagement.dto.NotificationRequest;
import com.hotelmanagement.dto.NotificationResponse;

public interface GuestNotificationService {

    NotificationResponse send(Long guestId, NotificationRequest request);
}
