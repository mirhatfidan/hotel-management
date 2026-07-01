package com.hotelmanagement.dto;

import com.hotelmanagement.entity.Hotel;

import java.time.LocalDateTime;

public record HotelResponse(
        Long id,
        String name,
        String address,
        String city,
        String country,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static HotelResponse from(Hotel hotel) {
        return new HotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getAddress(),
                hotel.getCity(),
                hotel.getCountry(),
                hotel.getPhone(),
                hotel.getCreatedAt(),
                hotel.getUpdatedAt()
        );
    }
}
