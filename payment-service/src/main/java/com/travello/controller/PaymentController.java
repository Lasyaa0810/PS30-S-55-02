package com.travello.controller;

import java.util.List;
import java.util.Optional;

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

import com.travello.entity.Payment;
import com.travello.security.JwtService;
import com.travello.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    private final JwtService jwtService;

    public PaymentController(
            PaymentService service,
            JwtService jwtService) {

        this.service = service;
        this.jwtService = jwtService;
    }


    // ==========================================
    // GET ALL PAYMENTS
    // ==========================================

    @GetMapping
    public List<Payment> getAllPayments() {

        return service.getAllPayments();
    }


    // ==========================================
    // GET LOGGED-IN USER'S PAYMENTS
    // ==========================================

    @GetMapping("/my")
    public ResponseEntity<?> getMyPayments(
            @RequestHeader("Authorization")
            String authorizationHeader) {

        try {

            if (authorizationHeader == null ||
                    !authorizationHeader.startsWith("Bearer ")) {

                return ResponseEntity
                        .status(401)
                        .body(
                            "Missing or invalid Authorization header"
                        );
            }

            String token =
                    authorizationHeader.substring(7);

            Long userId =
                    jwtService.extractUserId(token);

            List<Payment> payments =
                    service.getPaymentsByUserId(userId);

            return ResponseEntity.ok(payments);

        } catch (Exception e) {

            return ResponseEntity
                    .status(401)
                    .body(
                        "Invalid or expired JWT token"
                    );
        }
    }


    // ==========================================
    // GET PAYMENT BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(
            @PathVariable Long id) {

        Optional<Payment> payment =
                service.getPaymentById(id);

        return payment
                .map(ResponseEntity::ok)
                .orElse(
                    ResponseEntity
                            .notFound()
                            .build()
                );
    }


    // ==========================================
    // CREATE PAYMENT
    // ==========================================
    // This endpoint is called internally
    // by Booking Service using Feign.
    //
    // Booking Service already sets userId
    // from the user's JWT.
    // ==========================================

    @PostMapping
    public Payment createPayment(
            @RequestBody Payment payment) {

        return service.createPayment(payment);
    }


    // ==========================================
    // UPDATE PAYMENT
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(
            @PathVariable Long id,
            @RequestBody Payment payment) {

        Payment updated =
                service.updatePayment(
                        id,
                        payment
                );

        if (updated == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(updated);
    }


    // ==========================================
    // DELETE PAYMENT
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(
            @PathVariable Long id) {

        boolean deleted =
                service.deletePayment(id);

        if (!deleted) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity
                .noContent()
                .build();
    }


    // ==========================================
    // MARK PAYMENT SUCCESS USING PAYMENT ID
    // ==========================================

    @PutMapping("/{id}/success")
    public ResponseEntity<Payment> markPaymentSuccess(
            @PathVariable Long id) {

        Payment updated =
                service.markPaymentSuccess(id);

        if (updated == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(updated);
    }


    // ==========================================
    // MARK PAYMENT SUCCESS USING BOOKING ID
    // ==========================================

    @PutMapping("/booking/{bookingId}/success")
    public ResponseEntity<Payment>
            markPaymentSuccessByBookingId(
                    @PathVariable Long bookingId) {

        Payment updated =
                service.markPaymentSuccessByBookingId(
                        bookingId
                );

        if (updated == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(updated);
    }


    // ==========================================
    // REFUND PAYMENT USING BOOKING ID
    // ==========================================

    @PutMapping("/booking/{bookingId}/refund")
    public ResponseEntity<Payment>
            refundPaymentByBookingId(
                    @PathVariable Long bookingId) {

        Payment updated =
                service.refundPaymentByBookingId(
                        bookingId
                );

        if (updated == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }

        return ResponseEntity.ok(updated);
    }
}