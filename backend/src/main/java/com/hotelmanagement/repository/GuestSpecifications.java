package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Guest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Reusable, composable filter predicates for the guest list.
 */
public final class GuestSpecifications {

    // Turkish letters folded to ASCII so search is both case- and Turkish-insensitive.
    // İ/I/ı -> i, Ş/ş -> s, Ç/ç -> c, Ğ/ğ -> g, Ö/ö -> o, Ü/ü -> u.
    private static final String TR_FROM = "İIıŞşÇçĞğÖöÜü";
    private static final String TR_TO = "iiissccggoouu";

    private GuestSpecifications() {
    }

    /** Case- and Turkish-insensitive, partial match on last name. */
    public static Specification<Guest> lastNameContains(String lastName) {
        String needle = "%" + lastName + "%";
        return (root, query, cb) -> cb.like(fold(cb, root.get("lastName")), fold(cb, cb.literal(needle)));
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

    /** lower(translate(value, TR_FROM, TR_TO)) — folds Turkish letters, then lowercases. */
    private static Expression<String> fold(CriteriaBuilder cb, Expression<String> value) {
        return cb.lower(cb.function("translate", String.class, value, cb.literal(TR_FROM), cb.literal(TR_TO)));
    }
}
