package com.hotelmanagement.service;

import com.hotelmanagement.dto.HotelRequest;
import com.hotelmanagement.dto.HotelResponse;

import java.util.List;

public interface HotelService {

    List<HotelResponse> findAll();

    HotelResponse findById(Long id);

    HotelResponse create(HotelRequest request);

    HotelResponse update(Long id, HotelRequest request);

    void delete(Long id);
}
