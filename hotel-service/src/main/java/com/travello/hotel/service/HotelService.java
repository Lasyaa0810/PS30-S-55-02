package com.travello.hotel.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.travello.hotel.entity.Hotel;
import com.travello.hotel.repository.HotelRepository;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    public Hotel getHotelById(Long id) {
        return hotelRepository.findById(id).orElse(null);
    }

    public List<Hotel> getHotelsByDestination(String destination) {
        return hotelRepository.findByDestinationIgnoreCase(destination);
    }

    public Hotel createHotel(Hotel hotel) {
        return hotelRepository.save(hotel);
    }

    public Hotel updateHotel(Long id, Hotel updatedHotel) {
        Hotel existingHotel = hotelRepository.findById(id).orElse(null);

        if (existingHotel == null) {
            return null;
        }

        existingHotel.setName(updatedHotel.getName());
        existingHotel.setLocation(updatedHotel.getLocation());
        existingHotel.setDestination(updatedHotel.getDestination());
        existingHotel.setRating(updatedHotel.getRating());
        existingHotel.setDescription(updatedHotel.getDescription());
        existingHotel.setImageUrl(updatedHotel.getImageUrl());
        existingHotel.setAmenities(updatedHotel.getAmenities());
        existingHotel.setPricePerNight(updatedHotel.getPricePerNight());
        existingHotel.setAvailableRooms(updatedHotel.getAvailableRooms());

        return hotelRepository.save(existingHotel);
    }

    public boolean deleteHotel(Long id) {
        if (!hotelRepository.existsById(id)) {
            return false;
        }

        hotelRepository.deleteById(id);
        return true;
    }
}
