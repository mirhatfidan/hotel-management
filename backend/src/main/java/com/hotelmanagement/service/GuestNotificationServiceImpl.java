package com.hotelmanagement.service;

import com.hotelmanagement.dto.NotificationRequest;
import com.hotelmanagement.dto.NotificationResponse;
import com.hotelmanagement.entity.Guest;
import com.hotelmanagement.exception.BadRequestException;
import com.hotelmanagement.exception.ResourceNotFoundException;
import com.hotelmanagement.notification.NotificationChannel;
import com.hotelmanagement.notification.NotificationSender;
import com.hotelmanagement.repository.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class GuestNotificationServiceImpl implements GuestNotificationService {

    private static final String STUB_NOTE =
            "Notification accepted. Real email/SMS delivery is not enabled yet and will be integrated later.";

    private final GuestRepository guestRepository;
    private final Map<NotificationChannel, NotificationSender> senders;

    public GuestNotificationServiceImpl(GuestRepository guestRepository, List<NotificationSender> senderList) {
        this.guestRepository = guestRepository;
        this.senders = new EnumMap<>(NotificationChannel.class);
        for (NotificationSender sender : senderList) {
            this.senders.put(sender.channel(), sender);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse send(Long guestId, NotificationRequest request) {
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id " + guestId));

        NotificationSender sender = senders.get(request.channel());
        if (sender == null) {
            throw new BadRequestException("Unsupported notification channel: " + request.channel());
        }

        String recipient = sender.recipientOf(guest);
        if (!StringUtils.hasText(recipient)) {
            throw new BadRequestException(
                    "Guest has no " + request.channel() + " contact information. Add it before sending.");
        }

        sender.send(recipient, request.message());

        return new NotificationResponse(
                true,
                request.channel(),
                guest.getId(),
                recipient,
                request.message(),
                STUB_NOTE,
                LocalDateTime.now());
    }
}
