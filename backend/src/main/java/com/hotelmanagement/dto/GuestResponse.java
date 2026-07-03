package com.hotelmanagement.dto;

import com.hotelmanagement.entity.Guest;
import com.hotelmanagement.entity.Hotel;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GuestResponse(
        Long id,
        Long hotelId,
        String hotelName,
        String firstName,
        String lastName,
        String voucherNumber,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        String email,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static GuestResponse from(Guest guest) {
        Hotel hotel = guest.getHotel();
        return new GuestResponse(
                guest.getId(),
                hotel.getId(),
                hotel.getName(),
                guest.getFirstName(),
                guest.getLastName(),
                guest.getVoucherNumber(),
                guest.getCheckInDate(),
                guest.getCheckOutDate(),
                guest.getEmail(),
                guest.getPhone(),
                guest.getCreatedAt(),
                guest.getUpdatedAt()
        );
    }
}
