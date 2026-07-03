package com.hotelmanagement.notification;

import com.hotelmanagement.entity.Guest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationSender.class);

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.SMS;
    }

    @Override
    public String recipientOf(Guest guest) {
        return guest.getPhone();
    }

    @Override
    public void send(String recipient, String message) {
        // Stub: no real SMS is sent yet. A real SMS provider will replace this later.
        log.info("[STUB SMS] to={} message=\"{}\"", recipient, message);
    }
}
