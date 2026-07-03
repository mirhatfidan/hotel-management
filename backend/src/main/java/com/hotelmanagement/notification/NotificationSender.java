package com.hotelmanagement.notification;

import com.hotelmanagement.entity.Guest;

/**
 * Strategy for delivering a notification over a single channel.
 * Adding a new channel means adding a new implementation only (OCP).
 */
public interface NotificationSender {

    NotificationChannel channel();

    /** The address/number this channel would deliver to for the given guest. */
    String recipientOf(Guest guest);

    void send(String recipient, String message);
}
