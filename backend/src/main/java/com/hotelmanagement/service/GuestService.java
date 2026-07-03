package com.hotelmanagement.service;

import com.hotelmanagement.dto.GuestRequest;
import com.hotelmanagement.dto.GuestResponse;
import com.hotelmanagement.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface GuestService {

    PageResponse<GuestResponse> search(String lastName, String voucherNumber, Long hotelId, Pageable pageable);

    GuestResponse findById(Long id);

    GuestResponse create(GuestRequest request);

    GuestResponse update(Long id, GuestRequest request);

    void delete(Long id);
}
