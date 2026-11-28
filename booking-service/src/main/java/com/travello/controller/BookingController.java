
package com.travello.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.travello.entity.Booking;
import com.travello.security.JwtService;
import com.travello.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService service;
    private final JwtService jwtService;

    public BookingController(
            BookingService service,
            JwtService jwtService) {

        this.service = service;
        this.jwtService = jwtService;
    }

    // ==========================================
    // GET ALL BOOKINGS
    // ADMIN USE
    // ==========================================

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {

        return ResponseEntity.ok(service.getAllBookings());
    }

    // ==========================================
    // GET MY BOOKINGS
    // USER USE
    // ==========================================

    @GetMapping("/my")
    public ResponseEntity<?> getMyBookings(
            @RequestHeader(
                value = "Authorization",
                required = false
            ) String authorizationHeader) {

        try {

            Long userId = extractUserId(authorizationHeader);

            List<Booking> bookings =
                    service.getBookingsByUserId(userId);

            return ResponseEntity.ok(bookings);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired JWT token");
        }
    }

    // ==========================================
    // GET BOOKING BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(
            @PathVariable Long id) {

        try {

            Booking booking = service.getBookingById(id);

            return ResponseEntity.ok(booking);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Booking not found");
        }
    }

    // ==========================================
    // CREATE BOOKING
    // PREDEFINED OR CUSTOM TRIP
    // ==========================================

    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestHeader(
                value = "Authorization",
                required = false
            ) String authorizationHeader,
            @RequestBody Booking booking) {

        try {

            // Extract user ID from JWT.
            Long userId = extractUserId(authorizationHeader);

            // Never trust the user ID sent in the request body.
            booking.setUserId(userId);

            // Create booking and payment.
            Booking savedBooking =
                    service.createBooking(booking);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedBooking);

        } catch (SecurityException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Booking creation failed: " + e.getMessage());
        }
    }

    // ==========================================
    // UPDATE BOOKING
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(
            @PathVariable Long id,
            @RequestBody Booking booking) {

        try {

            Booking updated =
                    service.updateBooking(id, booking);

            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Booking not found: " + id);
        }
    }

    // ==========================================
    // DELETE BOOKING
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(
            @PathVariable Long id) {

        try {

            // Check whether booking exists first.
            service.getBookingById(id);

            service.deleteBooking(id);

            return ResponseEntity.noContent().build();

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Booking not found: " + id);
        }
    }

    // ==========================================
    // PAYMENT SUCCESS
    // ==========================================

    @PutMapping("/{id}/payment-success")
    public ResponseEntity<?> processPaymentSuccess(
            @PathVariable Long id) {

        try {

            Booking updated =
                    service.processPaymentSuccess(id);

            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Payment confirmation failed: " + e.getMessage());
        }
    }

    // ==========================================
    // CANCEL BOOKING & INITIATE SAGA REFUND
    // ==========================================

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long id) {

        try {

            Booking cancelled = service.cancelBooking(id);

            return ResponseEntity.ok(cancelled);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Cancellation failed: " + e.getMessage());
        }
    }

    // ==========================================
    // GET BOOKINGS BY USER ID
    // ==========================================

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getBookingsByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                service.getBookingsByUserId(userId)
        );
    }

    // ==========================================
    // JWT VALIDATION HELPER
    // ==========================================

    private Long extractUserId(String authorizationHeader) {

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            throw new SecurityException(
                    "Missing or invalid Authorization header");
        }

        String token =
                authorizationHeader.substring(7).trim();

        if (token.isEmpty()) {

            throw new SecurityException(
                    "JWT token is missing");
        }

        return jwtService.extractUserId(token);
    }
}
