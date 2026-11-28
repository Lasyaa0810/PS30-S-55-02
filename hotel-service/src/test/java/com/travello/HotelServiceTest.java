
package com.travello;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.travello.hotel.entity.Hotel;
import com.travello.hotel.repository.HotelRepository;
import com.travello.hotel.service.HotelService;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @InjectMocks
    private HotelService hotelService;

    // Creating sample hotel
    private Hotel createHotel() {

        Hotel hotel = new Hotel();

        hotel.setHotelId(1L);
        hotel.setName("Taj Hotel");
        hotel.setLocation("Mumbai");
        hotel.setDestination("Mumbai");
        hotel.setRating(4.5);
        hotel.setDescription("Luxury hotel");
        hotel.setImageUrl("taj.jpg");
        hotel.setAmenities("WiFi, Pool");
        hotel.setPricePerNight(5000.0);
        hotel.setAvailableRooms(10);

        return hotel;
    }

    // Test 1: Get all hotels
    @Test
    void testGetAllHotels() {

        List<Hotel> hotels = Arrays.asList(createHotel());

        when(hotelRepository.findAll()).thenReturn(hotels);

        List<Hotel> result = hotelService.getAllHotels();

        assertEquals(1, result.size());
        verify(hotelRepository).findAll();
    }

    // Test 2: Get hotel by valid ID
    @Test
    void testGetHotelById() {

        Hotel hotel = createHotel();

        when(hotelRepository.findById(1L))
                .thenReturn(Optional.of(hotel));

        Hotel result = hotelService.getHotelById(1L);

        assertNotNull(result);
        assertEquals("Taj Hotel", result.getName());
    }

    // Test 3: Get hotel by invalid ID
    @Test
    void testGetHotelByInvalidId() {

        when(hotelRepository.findById(100L))
                .thenReturn(Optional.empty());

        Hotel result = hotelService.getHotelById(100L);

        assertNull(result);
    }

    // Test 4: Get hotels by destination
    @Test
    void testGetHotelsByDestination() {

        List<Hotel> hotels = Arrays.asList(createHotel());

        when(hotelRepository.findByDestinationIgnoreCase("Mumbai"))
                .thenReturn(hotels);

        List<Hotel> result =
                hotelService.getHotelsByDestination("Mumbai");

        assertEquals(1, result.size());
        assertEquals("Mumbai", result.get(0).getDestination());
    }

    // Test 5: Create hotel
    @Test
    void testCreateHotel() {

        Hotel hotel = createHotel();

        when(hotelRepository.save(hotel)).thenReturn(hotel);

        Hotel result = hotelService.createHotel(hotel);

        assertNotNull(result);
        assertEquals("Taj Hotel", result.getName());

        verify(hotelRepository).save(hotel);
    }

    // Test 6: Update existing hotel
    @Test
    void testUpdateHotel() {

        Hotel existing = createHotel();

        Hotel updated = createHotel();

        updated.setName("Grand Taj");
        updated.setPricePerNight(6000.0);
        updated.setAvailableRooms(20);

        when(hotelRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(hotelRepository.save(existing))
                .thenReturn(existing);

        Hotel result = hotelService.updateHotel(1L, updated);

        assertNotNull(result);
        assertEquals("Grand Taj", result.getName());
        assertEquals(6000.0, result.getPricePerNight(), 0.001);
        assertEquals(Integer.valueOf(20), result.getAvailableRooms());
    }

    // Test 7: Update hotel not found
    @Test
    void testUpdateHotelNotFound() {

        Hotel updated = createHotel();

        when(hotelRepository.findById(100L))
                .thenReturn(Optional.empty());

        Hotel result = hotelService.updateHotel(100L, updated);

        assertNull(result);

        verify(hotelRepository, never()).save(any(Hotel.class));
    }

    // Test 8: Delete existing hotel
    @Test
    void testDeleteHotel() {

        when(hotelRepository.existsById(1L)).thenReturn(true);

        boolean result = hotelService.deleteHotel(1L);

        assertTrue(result);

        verify(hotelRepository).deleteById(1L);
    }

    // Test 9: Delete hotel not found
    @Test
    void testDeleteHotelNotFound() {

        when(hotelRepository.existsById(100L)).thenReturn(false);

        boolean result = hotelService.deleteHotel(100L);

        assertFalse(result);

        verify(hotelRepository, never()).deleteById(100L);
    }
}
