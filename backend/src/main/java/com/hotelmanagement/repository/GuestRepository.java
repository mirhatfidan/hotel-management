package com.hotelmanagement.repository;

import com.hotelmanagement.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GuestRepository extends JpaRepository<Guest, Long>, JpaSpecificationExecutor<Guest> {

    /** Used to enforce ON DELETE RESTRICT at the service layer. */
    boolean existsByHotelId(Long hotelId);

    long countByHotelId(Long hotelId);
}
