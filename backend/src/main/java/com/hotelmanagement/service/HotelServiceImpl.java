package com.hotelmanagement.service;

import com.hotelmanagement.dto.HotelRequest;
import com.hotelmanagement.dto.HotelResponse;
import com.hotelmanagement.entity.Hotel;
import com.hotelmanagement.exception.ConflictException;
import com.hotelmanagement.exception.ResourceNotFoundException;
import com.hotelmanagement.repository.GuestRepository;
import com.hotelmanagement.repository.HotelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final GuestRepository guestRepository;

    public HotelServiceImpl(HotelRepository hotelRepository, GuestRepository guestRepository) {
        this.hotelRepository = hotelRepository;
        this.guestRepository = guestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelResponse> findAll() {
        return hotelRepository.findAll().stream()
                .map(HotelResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HotelResponse findById(Long id) {
        return HotelResponse.from(getHotelOrThrow(id));
    }

    @Override
    @Transactional
    public HotelResponse create(HotelRequest request) {
        Hotel hotel = new Hotel();
        apply(hotel, request);
        return HotelResponse.from(hotelRepository.save(hotel));
    }

    @Override
    @Transactional
    public HotelResponse update(Long id, HotelRequest request) {
        Hotel hotel = getHotelOrThrow(id);
        apply(hotel, request);
        return HotelResponse.from(hotelRepository.save(hotel));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Hotel hotel = getHotelOrThrow(id);
        if (guestRepository.existsByHotelId(id)) {
            long count = guestRepository.countByHotelId(id);
            throw new ConflictException(
                    "Hotel cannot be deleted: it still has " + count + " guest(s). "
                            + "Remove or reassign the guests first.");
        }
        hotelRepository.delete(hotel);
    }

    private Hotel getHotelOrThrow(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id " + id));
    }

    private void apply(Hotel hotel, HotelRequest request) {
        hotel.setName(request.name());
        hotel.setAddress(request.address());
        hotel.setCity(request.city());
        hotel.setCountry(request.country());
        hotel.setPhone(request.phone());
    }
}
