
package com.travello.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.travello.entity.Payment;
import com.travello.repository.PaymentRepository;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @InjectMocks
    private PaymentService service;


    // TEST 1: GET ALL PAYMENTS

    @Test
    void testGetAllPayments() {

        Payment p1 = new Payment(5L, 10L, 15000.0, "PENDING");
        Payment p2 = new Payment(6L, 11L, 20000.0, "SUCCESS");

        when(repository.findAll())
                .thenReturn(List.of(p1, p2));

        List<Payment> result = service.getAllPayments();

        assertEquals(2, result.size());

        verify(repository).findAll();
    }


    // TEST 2: GET PAYMENTS BY USER ID

    @Test
    void testGetPaymentsByUserId() {

        Payment p1 = new Payment(5L, 10L, 15000.0, "PENDING");
        Payment p2 = new Payment(6L, 10L, 20000.0, "SUCCESS");

        when(repository.findByUserId(10L))
                .thenReturn(List.of(p1, p2));

        List<Payment> result = service.getPaymentsByUserId(10L);

        assertEquals(2, result.size());
        assertEquals(10L, result.get(0).getUserId());
        assertEquals(10L, result.get(1).getUserId());

        verify(repository).findByUserId(10L);
    }


    // TEST 3: GET PAYMENT BY ID

    @Test
    void testGetPaymentById() {

        Payment payment = new Payment(5L, 10L, 15000.0, "PENDING");
        payment.setPaymentId(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(payment));

        Optional<Payment> result = service.getPaymentById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getPaymentId());

        verify(repository).findById(1L);
    }


    // TEST 4: PAYMENT NOT FOUND BY ID

    @Test
    void testGetPaymentByInvalidId() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Payment> result = service.getPaymentById(99L);

        assertTrue(result.isEmpty());

        verify(repository).findById(99L);
    }


    // TEST 5: CREATE PAYMENT

    @Test
    void testCreatePayment() {

        Payment payment = new Payment(
                5L, 10L, 15000.0, "PENDING"
        );

        payment.setPaymentId(1L);

        when(repository.save(payment))
                .thenReturn(payment);

        Payment result = service.createPayment(payment);

        assertNotNull(result);
        assertEquals(1L, result.getPaymentId());
        assertEquals(5L, result.getBookingId());
        assertEquals(10L, result.getUserId());
        assertEquals(15000.0, result.getAmount());
        assertEquals("PENDING", result.getStatus());

        verify(repository).save(payment);
    }


    // TEST 6: UPDATE PAYMENT

    @Test
    void testUpdatePayment() {

        Payment existing = new Payment(
                5L, 10L, 15000.0, "PENDING"
        );

        existing.setPaymentId(1L);

        Payment updated = new Payment(
                6L, 11L, 20000.0, "SUCCESS"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing))
                .thenReturn(existing);

        Payment result = service.updatePayment(1L, updated);

        assertNotNull(result);
        assertEquals(6L, result.getBookingId());
        assertEquals(11L, result.getUserId());
        assertEquals(20000.0, result.getAmount());
        assertEquals("SUCCESS", result.getStatus());

        verify(repository).findById(1L);
        verify(repository).save(existing);
    }


    // TEST 7: UPDATE NON-EXISTING PAYMENT

    @Test
    void testUpdatePaymentNotFound() {

        Payment updated = new Payment(
                6L, 11L, 20000.0, "SUCCESS"
        );

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        Payment result = service.updatePayment(99L, updated);

        assertNull(result);

        verify(repository).findById(99L);
        verify(repository, never()).save(any(Payment.class));
    }


    // TEST 8: DELETE EXISTING PAYMENT

    @Test
    void testDeletePayment() {

        when(repository.existsById(1L))
                .thenReturn(true);

        boolean result = service.deletePayment(1L);

        assertTrue(result);

        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }


    // TEST 9: DELETE NON-EXISTING PAYMENT

    @Test
    void testDeletePaymentNotFound() {

        when(repository.existsById(99L))
                .thenReturn(false);

        boolean result = service.deletePayment(99L);

        assertFalse(result);

        verify(repository).existsById(99L);
        verify(repository, never()).deleteById(99L);
    }


    // TEST 10: MARK PAYMENT SUCCESS BY PAYMENT ID

    @Test
    void testMarkPaymentSuccess() {

        Payment payment = new Payment(
                5L, 10L, 15000.0, "PENDING"
        );

        payment.setPaymentId(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(payment));

        when(repository.save(payment))
                .thenReturn(payment);

        Payment result = service.markPaymentSuccess(1L);

        assertNotNull(result);
        assertEquals("SUCCESS", result.getStatus());

        verify(repository).findById(1L);
        verify(repository).save(payment);
    }


    // TEST 11: MARK PAYMENT SUCCESS BY BOOKING ID

    @Test
    void testMarkPaymentSuccessByBookingId() {

        Payment payment = new Payment(
                5L, 10L, 15000.0, "PENDING"
        );

        payment.setPaymentId(1L);

        when(repository.findByBookingId(5L))
                .thenReturn(Optional.of(payment));

        when(repository.save(payment))
                .thenReturn(payment);

        Payment result = service.markPaymentSuccessByBookingId(5L);

        assertNotNull(result);
        assertEquals(5L, result.getBookingId());
        assertEquals("SUCCESS", result.getStatus());

        verify(repository).findByBookingId(5L);
        verify(repository).save(payment);
    }


    // TEST 12: PAYMENT NOT FOUND BY PAYMENT ID

    @Test
    void testMarkPaymentSuccessWhenPaymentNotFound() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        Payment result = service.markPaymentSuccess(99L);

        assertNull(result);

        verify(repository).findById(99L);
        verify(repository, never()).save(any(Payment.class));
    }


    // TEST 13: PAYMENT NOT FOUND BY BOOKING ID

    @Test
    void testMarkPaymentSuccessByBookingIdWhenPaymentNotFound() {

        when(repository.findByBookingId(99L))
                .thenReturn(Optional.empty());

        Payment result = service.markPaymentSuccessByBookingId(99L);

        assertNull(result);

        verify(repository).findByBookingId(99L);
        verify(repository, never()).save(any(Payment.class));
    }


    // TEST 14: VERIFY PAYMENT AMOUNT

    @Test
    void testPaymentAmount() {

        Payment payment = new Payment(
                5L, 10L, 25000.0, "PENDING"
        );

        when(repository.save(payment))
                .thenReturn(payment);

        Payment result = service.createPayment(payment);

        assertEquals(25000.0, result.getAmount());
        assertEquals(5L, result.getBookingId());

        verify(repository).save(payment);
    }


    // TEST 15: REFUND PAYMENT BY BOOKING ID

    @Test
    void testRefundPaymentByBookingId() {

        Payment payment = new Payment(
                5L, 10L, 25000.0, "SUCCESS"
        );
        payment.setPaymentId(1L);

        when(repository.findByBookingId(5L))
                .thenReturn(Optional.of(payment));

        when(repository.save(any(Payment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Payment result = service.refundPaymentByBookingId(5L);

        assertNotNull(result);
        assertEquals("REFUNDED", result.getStatus());
        assertEquals(5L, result.getBookingId());

        verify(repository).findByBookingId(5L);
        verify(repository).save(payment);
    }

}
