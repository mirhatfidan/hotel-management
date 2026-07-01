package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Guest;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Reusable, composable filter predicates for the guest list.
 */
public final class GuestSpecifications {

    private GuestSpecifications() {
    }

    /** Case-insensitive, partial match on last name. */
    public static Specification<Guest> lastNameContains(String lastName) {
        String needle = "%" + lastName.toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("lastName")), needle);
    }

    /** Case-insensitive, partial match on voucher number. */
    public static Specification<Guest> voucherNumberContains(String voucherNumber) {
        String needle = "%" + voucherNumber.toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("voucherNumber")), needle);
    }

    /** Exact match on the related hotel id. */
    public static Specification<Guest> hotelIdEquals(Long hotelId) {
        return (root, query, cb) ->
                cb.equal(root.get("hotel").get("id"), hotelId);
    }
}
