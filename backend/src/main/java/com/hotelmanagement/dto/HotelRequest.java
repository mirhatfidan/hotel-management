package com.hotelmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record HotelRequest(

        @NotBlank(message = "name is required")
        @Size(max = 150, message = "name must be at most 150 characters")
        String name,

        @Size(max = 255, message = "address must be at most 255 characters")
        String address,

        @Size(max = 100, message = "city must be at most 100 characters")
        String city,

        @Size(max = 100, message = "country must be at most 100 characters")
        String country,

        // Optional. When present, must be 7-20 chars of digits with optional leading '+'
        // and spaces, hyphens or parentheses as separators (e.g. +90 (212) 123-4567).
        @Pattern(
                regexp = "^\\s*$|^\\+?[0-9\\s()\\-]{7,20}$",
                message = "phone must contain only digits and + ( ) - spaces (7-20 characters)"
        )
        String phone
) {
}
