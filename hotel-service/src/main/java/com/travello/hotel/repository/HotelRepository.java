package com.travello.hotel.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.travello.hotel.entity.Hotel;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByDestinationIgnoreCase(String destination);

}