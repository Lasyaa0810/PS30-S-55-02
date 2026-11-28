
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

import com.travello.flight.Flight;
import com.travello.flight.FlightRepository;
import com.travello.flight.FlightService;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private FlightService flightService;

    // Creating sample flight
    private Flight createFlight() {

        Flight flight = new Flight();

        flight.setFlightId(1L);
        flight.setAirline("IndiGo");
        flight.setFlightNumber("6E101");
        flight.setSource("Hyderabad");
        flight.setDestination("Delhi");
        flight.setDepartureTime("10:00 AM");
        flight.setArrivalTime("12:30 PM");
        flight.setPrice(5000.0);
        flight.setAvailableSeats(100);

        return flight;
    }

    // Test 1: Get all flights
    @Test
    void testGetAllFlights() {

        List<Flight> flights =
                Arrays.asList(createFlight());

        when(flightRepository.findAll()).thenReturn(flights);

        List<Flight> result = flightService.getAllFlights();

        assertEquals(1, result.size());
        assertEquals("IndiGo", result.get(0).getAirline());

        verify(flightRepository).findAll();
    }

    // Test 2: Get flight by valid ID
    @Test
    void testGetFlightById() {

        Flight flight = createFlight();

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        Flight result = flightService.getFlightById(1L);

        assertNotNull(result);
        assertEquals("6E101", result.getFlightNumber());
    }

    // Test 3: Get flight by invalid ID
    @Test
    void testGetFlightByInvalidId() {

        when(flightRepository.findById(100L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> flightService.getFlightById(100L)
        );

        assertEquals(
                "Flight not found with id: 100",
                exception.getMessage()
        );
    }

    // Test 4: Search flights
    @Test
    void testSearchFlights() {

        List<Flight> flights =
                Arrays.asList(createFlight());

        when(flightRepository
                .findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        "Hyderabad", "Delhi"))
                .thenReturn(flights);

        List<Flight> result =
                flightService.searchFlights("Hyderabad", "Delhi");

        assertEquals(1, result.size());
        assertEquals("Delhi", result.get(0).getDestination());
    }

    // Test 5: Create flight
    @Test
    void testCreateFlight() {

        Flight flight = createFlight();

        when(flightRepository.save(flight))
                .thenReturn(flight);

        Flight result = flightService.createFlight(flight);

        assertNotNull(result);
        assertEquals("IndiGo", result.getAirline());

        verify(flightRepository).save(flight);
    }

    // Test 6: Update existing flight
    @Test
    void testUpdateFlight() {

        Flight existing = createFlight();

        Flight updated = createFlight();

        updated.setAirline("Air India");
        updated.setFlightNumber("AI202");
        updated.setPrice(6500.0);
        updated.setAvailableSeats(80);

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(flightRepository.save(existing))
                .thenReturn(existing);

        Flight result =
                flightService.updateFlight(1L, updated);

        assertNotNull(result);
        assertEquals("Air India", result.getAirline());
        assertEquals("AI202", result.getFlightNumber());
        assertEquals(6500.0, result.getPrice(), 0.001);
        assertEquals(Integer.valueOf(80), result.getAvailableSeats());
    }

    // Test 7: Update flight with invalid ID
    @Test
    void testUpdateFlightNotFound() {

        Flight updated = createFlight();

        when(flightRepository.findById(100L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> flightService.updateFlight(100L, updated)
        );

        assertEquals(
                "Flight not found with id: 100",
                exception.getMessage()
        );

        verify(flightRepository, never()).save(any(Flight.class));
    }

    // Test 8: Delete existing flight
    @Test
    void testDeleteFlight() {

        when(flightRepository.existsById(1L))
                .thenReturn(true);

        assertDoesNotThrow(
                () -> flightService.deleteFlight(1L)
        );

        verify(flightRepository).deleteById(1L);
    }

    // Test 9: Delete flight with invalid ID
    @Test
    void testDeleteFlightNotFound() {

        when(flightRepository.existsById(100L))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> flightService.deleteFlight(100L)
        );

        assertEquals(
                "Flight not found with id: 100",
                exception.getMessage()
        );

        verify(flightRepository, never()).deleteById(100L);
    }
}
