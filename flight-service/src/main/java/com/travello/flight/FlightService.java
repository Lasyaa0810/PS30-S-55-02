package com.travello.flight;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {

        this.flightRepository = flightRepository;

    }

    public List<Flight> getAllFlights() {

        return flightRepository.findAll();

    }

    public Flight getFlightById(Long id) {

        return flightRepository.findById(id)

                .orElseThrow(
                        () -> new RuntimeException(
                                "Flight not found with id: " + id
                        )
                );

    }

    public List<Flight> searchFlights(
            String source,
            String destination) {

        return flightRepository
                .findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        source,
                        destination
                );

    }

    public Flight createFlight(Flight flight) {

        return flightRepository.save(flight);

    }

    public Flight updateFlight(
            Long id,
            Flight updatedFlight) {

        Flight existingFlight =
                flightRepository.findById(id)

                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Flight not found with id: "
                                                + id
                                )
                        );

        existingFlight.setAirline(
                updatedFlight.getAirline()
        );

        existingFlight.setFlightNumber(
                updatedFlight.getFlightNumber()
        );

        existingFlight.setSource(
                updatedFlight.getSource()
        );

        existingFlight.setDestination(
                updatedFlight.getDestination()
        );

        existingFlight.setDepartureTime(
                updatedFlight.getDepartureTime()
        );

        existingFlight.setArrivalTime(
                updatedFlight.getArrivalTime()
        );

        existingFlight.setPrice(
                updatedFlight.getPrice()
        );

        existingFlight.setAvailableSeats(
                updatedFlight.getAvailableSeats()
        );

        return flightRepository.save(existingFlight);

    }

    public void deleteFlight(Long id) {

        if (!flightRepository.existsById(id)) {

            throw new RuntimeException(
                    "Flight not found with id: " + id
            );

        }

        flightRepository.deleteById(id);

    }

}