package com.hotelmanagement.notification;

import com.hotelmanagement.entity.Guest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationSender.class);

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public String recipientOf(Guest guest) {
        return guest.getEmail();
    }

    @Override
    public void send(String recipient, String message) {
        // Stub: no real email is sent yet. A real email provider will replace this later.
        log.info("[STUB EMAIL] to={} message=\"{}\"", recipient, message);
    }
}
