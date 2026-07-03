package com.hotelmanagement.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record GuestRequest(

        @NotNull(message = "hotelId is required")
        Long hotelId,

        @NotBlank(message = "firstName is required")
        @Size(max = 100, message = "firstName must be at most 100 characters")
        String firstName,

        @NotBlank(message = "lastName is required")
        @Size(max = 100, message = "lastName must be at most 100 characters")
        String lastName,

        @NotBlank(message = "voucherNumber is required")
        @Size(max = 50, message = "voucherNumber must be at most 50 characters")
        String voucherNumber,

        LocalDate checkInDate,

        LocalDate checkOutDate,

        @Email(message = "email must be a valid email address")
        @Size(max = 255, message = "email must be at most 255 characters")
        String email,

        @Pattern(
                regexp = "^\\s*$|^\\+?[0-9\\s()\\-]{7,20}$",
                message = "phone must contain only digits and + ( ) - spaces (7-20 characters)"
        )
        String phone
) {

    @AssertTrue(message = "checkOutDate must be on or after checkInDate")
    public boolean isCheckOutDateValid() {
        if (checkInDate == null || checkOutDate == null) {
            return true;
        }
        return !checkOutDate.isBefore(checkInDate);
    }
}
