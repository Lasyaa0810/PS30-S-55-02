package com.travello.hotel.service;

import com.travello.hotel.entity.Hotel;
import com.travello.hotel.repository.HotelRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
        return hotelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));
    }

    public List<Hotel> getHotelsByDestination(String destination) {
        return hotelRepository.findByDestinationIgnoreCase(destination);
    }

    public Hotel createHotel(Hotel hotel) {
        return hotelRepository.save(hotel);
    }

    public Hotel updateHotel(Long id, Hotel updatedHotel) {
        Hotel hotel = getHotelById(id);

        hotel.setName(updatedHotel.getName());
        hotel.setLocation(updatedHotel.getLocation());
        hotel.setDestination(updatedHotel.getDestination());
        hotel.setRating(updatedHotel.getRating());
        hotel.setDescription(updatedHotel.getDescription());
        hotel.setImageUrl(updatedHotel.getImageUrl());
        hotel.setAmenities(updatedHotel.getAmenities());
        hotel.setPricePerNight(updatedHotel.getPricePerNight());
        hotel.setAvailableRooms(updatedHotel.getAvailableRooms());

        return hotelRepository.save(hotel);
    }

    public void deleteHotel(Long id) {
        hotelRepository.deleteById(id);
    }
}
