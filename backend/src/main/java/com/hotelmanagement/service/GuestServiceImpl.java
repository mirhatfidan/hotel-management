package com.hotelmanagement.service;

import com.hotelmanagement.dto.GuestRequest;
import com.hotelmanagement.dto.GuestResponse;
import com.hotelmanagement.dto.PageResponse;
import com.hotelmanagement.entity.Guest;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.exception.BadRequestException;
import com.hotelmanagement.exception.ResourceNotFoundException;
import com.hotelmanagement.repository.GuestRepository;
import com.hotelmanagement.repository.GuestSpecifications;
import com.hotelmanagement.repository.HotelRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
public class GuestServiceImpl implements GuestService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "id", "voucherNumber", "checkInDate", "checkOutDate", "lastName", "firstName", "createdAt");

    private final GuestRepository guestRepository;
    private final HotelRepository hotelRepository;

    public GuestServiceImpl(GuestRepository guestRepository, HotelRepository hotelRepository) {
        this.guestRepository = guestRepository;
        this.hotelRepository = hotelRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GuestResponse> search(String lastName, String voucherNumber, Long hotelId, Pageable pageable) {
        validateSort(pageable);

        Specification<Guest> spec = Specification.where(null);
        if (StringUtils.hasText(lastName)) {
            spec = spec.and(GuestSpecifications.lastNameContains(lastName.trim()));
        }
        if (StringUtils.hasText(voucherNumber)) {
            spec = spec.and(GuestSpecifications.voucherNumberContains(voucherNumber.trim()));
        }
        if (hotelId != null) {
            spec = spec.and(GuestSpecifications.hotelIdEquals(hotelId));
        }

        return PageResponse.from(guestRepository.findAll(spec, pageable).map(GuestResponse::from));
    }

    @Override
    @Transactional(readOnly = true)
    public GuestResponse findById(Long id) {
        return GuestResponse.from(getGuestOrThrow(id));
    }

    @Override
    @Transactional
    public GuestResponse create(GuestRequest request) {
        Guest guest = new Guest();
        guest.setHotel(getHotelOrThrow(request.hotelId()));
        applyScalarFields(guest, request);
        return GuestResponse.from(guestRepository.save(guest));
    }

    @Override
    @Transactional
    public GuestResponse update(Long id, GuestRequest request) {
        Guest guest = getGuestOrThrow(id);
        if (!guest.getHotel().getId().equals(request.hotelId())) {
            guest.setHotel(getHotelOrThrow(request.hotelId()));
        }
        applyScalarFields(guest, request);
        return GuestResponse.from(guestRepository.save(guest));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Guest guest = getGuestOrThrow(id);
        guestRepository.delete(guest);
    }

    private void validateSort(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())) {
                throw new BadRequestException("Invalid sort property: " + order.getProperty()
                        + ". Allowed: " + ALLOWED_SORT_PROPERTIES);
            }
        }
    }

    private Guest getGuestOrThrow(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id " + id));
    }

    private Hotel getHotelOrThrow(Long hotelId) {
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id " + hotelId));
    }

    private void applyScalarFields(Guest guest, GuestRequest request) {
        guest.setFirstName(request.firstName());
        guest.setLastName(request.lastName());
        guest.setVoucherNumber(request.voucherNumber());
        guest.setCheckInDate(request.checkInDate());
        guest.setCheckOutDate(request.checkOutDate());
        guest.setEmail(request.email());
        guest.setPhone(request.phone());
    }
}
