package com.travello.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.travello.entity.Payment;
import com.travello.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return repository.findAll();
    }

    // Get payments of a particular user
    public List<Payment> getPaymentsByUserId(Long userId) {
        return repository.findByUserId(userId);
    }

    // Get payment by ID
    public Optional<Payment> getPaymentById(Long id) {
        return repository.findById(id);
    }

    // Create payment
    public Payment createPayment(Payment payment) {
        return repository.save(payment);
    }

    // Update payment
    public Payment updatePayment(
            Long id,
            Payment payment) {

        Optional<Payment> existingPayment =
                repository.findById(id);

        if (existingPayment.isPresent()) {

            Payment existing =
                    existingPayment.get();

            existing.setBookingId(
                    payment.getBookingId()
            );

            existing.setUserId(
                    payment.getUserId()
            );

            existing.setAmount(
                    payment.getAmount()
            );

            existing.setStatus(
                    payment.getStatus()
            );

            return repository.save(existing);
        }

        return null;
    }

    // Delete payment
    public boolean deletePayment(Long id) {

        if (repository.existsById(id)) {

            repository.deleteById(id);

            return true;
        }

        return false;
    }

    // Mark payment success using payment ID
    public Payment markPaymentSuccess(Long id) {

        Optional<Payment> existingPayment =
                repository.findById(id);

        if (existingPayment.isPresent()) {

            Payment payment =
                    existingPayment.get();

            payment.setStatus("SUCCESS");

            return repository.save(payment);
        }

        return null;
    }

    // Mark payment success using booking ID
    public Payment markPaymentSuccessByBookingId(
            Long bookingId) {

        Optional<Payment> existingPayment =
                repository.findByBookingId(bookingId);

        if (existingPayment.isPresent()) {

            Payment payment =
                    existingPayment.get();

            payment.setStatus("SUCCESS");

            return repository.save(payment);
        }

        return null;
    }

    // Refund payment using booking ID (Saga compensation)
    public Payment refundPaymentByBookingId(Long bookingId) {

        Optional<Payment> existingPayment =
                repository.findByBookingId(bookingId);

        if (existingPayment.isPresent()) {

            Payment payment = existingPayment.get();
            payment.setStatus("REFUNDED");

            return repository.save(payment);
        }

        return null;
    }
}