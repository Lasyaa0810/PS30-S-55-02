package com.travello.flight;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {

        this.flightService = flightService;

    }

    // Get all flights

    @GetMapping
    public List<Flight> getAllFlights() {

        return flightService.getAllFlights();

    }

    // Get flight by ID

    @GetMapping("/{id}")
    public ResponseEntity<Flight> getFlightById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                flightService.getFlightById(id)
        );

    }

    // Search flights by source and destination

    @GetMapping("/search")
    public List<Flight> searchFlights(
            @RequestParam String source,
            @RequestParam String destination) {

        return flightService.searchFlights(
                source,
                destination
        );

    }

    // Create flight

    @PostMapping
    public ResponseEntity<Flight> createFlight(
            @RequestBody Flight flight) {

        return ResponseEntity.ok(
                flightService.createFlight(flight)
        );

    }

    // Update flight

    @PutMapping("/{id}")
    public ResponseEntity<Flight> updateFlight(
            @PathVariable Long id,
            @RequestBody Flight flight) {

        return ResponseEntity.ok(
                flightService.updateFlight(id, flight)
        );

    }

    // Delete flight

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFlight(
            @PathVariable Long id) {

        flightService.deleteFlight(id);

        return ResponseEntity.ok(
                "Flight deleted successfully"
        );

    }

}