package com.travello.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.travello.dto.Payment;

@FeignClient(name = "PAYMENT-SERVICE")
public interface PaymentClient {

    @PostMapping("/api/payments")
    Payment createPayment(@RequestBody Payment payment);

    @PutMapping("/api/payments/booking/{bookingId}/success")
    Payment markPaymentSuccessByBookingId(
            @PathVariable("bookingId") Long bookingId);

    @PutMapping("/api/payments/booking/{bookingId}/refund")
    Payment refundPaymentByBookingId(
            @PathVariable("bookingId") Long bookingId);
}