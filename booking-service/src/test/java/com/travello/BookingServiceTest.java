
package com.travello;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.travello.client.PackageClient;
import com.travello.client.PaymentClient;
import com.travello.dto.Payment;
import com.travello.dto.TravelPackage;
import com.travello.entity.Booking;
import com.travello.repository.BookingRepository;
import com.travello.service.BookingService;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository repository;

    @Mock
    private PaymentClient paymentClient;

    @Mock
    private PackageClient packageClient;

    @InjectMocks
    private BookingService service;


    // TEST 1: GET ALL BOOKINGS

    @Test
    void testGetAllBookings() {

        Booking b1 = new Booking(101L, 2L, "PENDING");
        Booking b2 = new Booking(102L, 3L, "PENDING");

        when(repository.findAll())
                .thenReturn(List.of(b1, b2));

        List<Booking> result = service.getAllBookings();

        assertEquals(2, result.size());

        verify(repository).findAll();
    }


    // TEST 2: GET BOOKING BY ID

    @Test
    void testGetBookingById() {

        Booking booking = new Booking(101L, 2L, "PENDING");
        booking.setBookingId(5L);

        when(repository.findById(5L))
                .thenReturn(Optional.of(booking));

        Booking result = service.getBookingById(5L);

        assertNotNull(result);
        assertEquals(5L, result.getBookingId());

        verify(repository).findById(5L);
    }


    // TEST 3: BOOKING NOT FOUND

    @Test
    void testGetBookingByInvalidId() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.getBookingById(99L)
        );

        assertEquals(
                "Booking not found: 99",
                exception.getMessage()
        );

        verify(repository).findById(99L);
    }


    // TEST 4: GET BOOKINGS BY USER ID

    @Test
    void testGetBookingsByUserId() {

        Booking booking = new Booking(101L, 2L, "PENDING");

        when(repository.findByUserId(101L))
                .thenReturn(List.of(booking));

        List<Booking> result =
                service.getBookingsByUserId(101L);

        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getUserId());

        verify(repository).findByUserId(101L);
    }


    // TEST 5: CREATE PREDEFINED BOOKING

    @Test
    void testCreatePredefinedBooking() {

        Booking booking = new Booking(101L, 2L, "PENDING");
        booking.setTripType("PREDEFINED");

        Booking savedBooking = new Booking(101L, 2L, "PENDING");
        savedBooking.setBookingId(5L);
        savedBooking.setTripType("PREDEFINED");

        TravelPackage travelPackage = new TravelPackage();
        travelPackage.setPackageId(2L);
        travelPackage.setDestination("Goa");
        travelPackage.setPrice(15000.0);
        travelPackage.setAvailability(21);

        when(packageClient.getPackageById(2L))
                .thenReturn(travelPackage);

        when(repository.save(booking))
                .thenReturn(savedBooking);

        Booking result = service.createBooking(booking);

        assertNotNull(result);
        assertEquals(5L, result.getBookingId());
        assertEquals(101L, result.getUserId());
        assertEquals(2L, result.getPackageId());
        assertEquals("PREDEFINED", booking.getTripType());
        assertEquals("PENDING", booking.getStatus());
        assertEquals(15000.0, booking.getTotalAmount());

        verify(packageClient).getPackageById(2L);
        verify(repository).save(booking);
        verify(paymentClient).createPayment(any(Payment.class));
    }


    // TEST 6: PREDEFINED BOOKING WITHOUT PACKAGE ID

    @Test
    void testCreatePredefinedBookingWithoutPackageId() {

        Booking booking = new Booking(101L, null, "PENDING");
        booking.setTripType("PREDEFINED");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.createBooking(booking)
        );

        assertEquals(
                "Package ID is required for predefined trips",
                exception.getMessage()
        );

        verify(repository, never()).save(any(Booking.class));
        verify(paymentClient, never()).createPayment(any(Payment.class));
    }


    // TEST 7: PACKAGE NOT AVAILABLE

    @Test
    void testCreateBookingWhenPackageNotAvailable() {

        Booking booking = new Booking(101L, 2L, "PENDING");
        booking.setTripType("PREDEFINED");

        TravelPackage travelPackage = new TravelPackage();
        travelPackage.setPackageId(2L);
        travelPackage.setPrice(15000.0);
        travelPackage.setAvailability(0);

        when(packageClient.getPackageById(2L))
                .thenReturn(travelPackage);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.createBooking(booking)
        );

        assertEquals(
                "Package is not available",
                exception.getMessage()
        );

        verify(repository, never()).save(any(Booking.class));
        verify(paymentClient, never()).createPayment(any(Payment.class));
    }


    // TEST 8: CUSTOM BOOKING WITHOUT DESTINATIONS

    @Test
    void testCreateCustomBookingWithoutDestinations() {

        Booking booking = new Booking(101L, null, "PENDING");
        booking.setTripType("CUSTOM");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.createBooking(booking)
        );

        assertEquals(
                "At least one destination is required",
                exception.getMessage()
        );

        verify(repository, never()).save(any(Booking.class));
    }


    // TEST 9: INVALID TRIP TYPE

    @Test
    void testCreateBookingWithInvalidTripType() {

        Booking booking = new Booking(101L, null, "PENDING");
        booking.setTripType("INVALID");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.createBooking(booking)
        );

        assertEquals(
                "Trip type must be PREDEFINED or CUSTOM",
                exception.getMessage()
        );

        verify(repository, never()).save(any(Booking.class));
    }


    // TEST 10: UPDATE BOOKING

    @Test
    void testUpdateBooking() {

        Booking existing = new Booking(101L, 2L, "PENDING");
        existing.setBookingId(5L);

        Booking updated = new Booking(101L, 3L, "PENDING");
        updated.setTripType("PREDEFINED");
        updated.setHotelName("Taj Hotel");
        updated.setHotelPrice(5000.0);
        updated.setFlightNumber("AI101");
        updated.setFlightAirline("Air India");
        updated.setFlightPrice(3000.0);
        updated.setTotalAmount(23000.0);

        when(repository.findById(5L))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing))
                .thenReturn(existing);

        Booking result = service.updateBooking(5L, updated);

        assertNotNull(result);
        assertEquals(3L, result.getPackageId());
        assertEquals("Taj Hotel", result.getHotelName());
        assertEquals(5000.0, result.getHotelPrice());
        assertEquals("AI101", result.getFlightNumber());
        assertEquals("Air India", result.getFlightAirline());
        assertEquals(3000.0, result.getFlightPrice());
        assertEquals(23000.0, result.getTotalAmount());

        verify(repository).findById(5L);
        verify(repository).save(existing);
    }


    // TEST 11: DELETE BOOKING

    @Test
    void testDeleteBooking() {

        doNothing().when(repository).deleteById(5L);

        assertDoesNotThrow(() -> service.deleteBooking(5L));

        verify(repository).deleteById(5L);
    }


    // TEST 12: PAYMENT SUCCESS FOR PREDEFINED BOOKING

    @Test
    void testProcessPaymentSuccess() {

        Booking booking = new Booking(101L, 2L, "PENDING");
        booking.setBookingId(5L);
        booking.setTripType("PREDEFINED");

        Payment payment = new Payment(
                5L,
                101L,
                15000.0,
                "SUCCESS"
        );

        when(repository.findById(5L))
                .thenReturn(Optional.of(booking));

        when(paymentClient.markPaymentSuccessByBookingId(5L))
                .thenReturn(payment);

        when(repository.save(booking))
                .thenReturn(booking);

        Booking result = service.processPaymentSuccess(5L);

        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());

        verify(repository).findById(5L);
        verify(paymentClient).markPaymentSuccessByBookingId(5L);
        verify(packageClient).decreaseAvailability(2L);
        verify(repository).save(booking);
    }


    // TEST 13: PAYMENT SUCCESS FOR CUSTOM BOOKING

    @Test
    void testProcessPaymentSuccessForCustomBooking() {

        Booking booking = new Booking(101L, null, "PENDING");
        booking.setBookingId(6L);
        booking.setTripType("CUSTOM");

        Payment payment = new Payment(
                6L,
                101L,
                8000.0,
                "SUCCESS"
        );

        when(repository.findById(6L))
                .thenReturn(Optional.of(booking));

        when(paymentClient.markPaymentSuccessByBookingId(6L))
                .thenReturn(payment);

        when(repository.save(booking))
                .thenReturn(booking);

        Booking result = service.processPaymentSuccess(6L);

        assertEquals("CONFIRMED", result.getStatus());

        verify(paymentClient).markPaymentSuccessByBookingId(6L);
        verify(packageClient, never()).decreaseAvailability(anyLong());
        verify(repository).save(booking);
    }


    // TEST 14: PAYMENT SUCCESS WHEN BOOKING NOT FOUND

    @Test
    void testProcessPaymentSuccessWhenBookingNotFound() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.processPaymentSuccess(99L)
        );

        assertEquals(
                "Booking not found: 99",
                exception.getMessage()
        );

        verify(paymentClient, never())
                .markPaymentSuccessByBookingId(anyLong());

        verify(packageClient, never())
                .decreaseAvailability(anyLong());

        verify(repository, never()).save(any(Booking.class));
    }


    // TEST 15: PAYMENT FAILED

    @Test
    void testProcessPaymentSuccessWhenPaymentFails() {

        Booking booking = new Booking(101L, 2L, "PENDING");
        booking.setBookingId(5L);
        booking.setTripType("PREDEFINED");

        Payment payment = new Payment(
                5L,
                101L,
                15000.0,
                "PENDING"
        );

        when(repository.findById(5L))
                .thenReturn(Optional.of(booking));

        when(paymentClient.markPaymentSuccessByBookingId(5L))
                .thenReturn(payment);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.processPaymentSuccess(5L)
        );

        assertEquals(
                "Payment was not successful",
                exception.getMessage()
        );

        verify(paymentClient).markPaymentSuccessByBookingId(5L);

        verify(packageClient, never())
                .decreaseAvailability(anyLong());

        verify(repository, never()).save(any(Booking.class));
    }


    // TEST 16: SEASONAL PROMO CODE DISCOUNT (VOYAGECRAFT10)

    @Test
    void testCreateBookingWithPromoCodeDiscount() {

        Booking booking = new Booking(101L, 2L, "PENDING");
        booking.setTripType("PREDEFINED");
        booking.setPromoCode("VOYAGECRAFT10");

        TravelPackage travelPackage = new TravelPackage();
        travelPackage.setPackageId(2L);
        travelPackage.setPrice(20000.0);
        travelPackage.setAvailability(10);

        when(packageClient.getPackageById(2L))
                .thenReturn(travelPackage);

        when(repository.save(any(Booking.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Booking result = service.createBooking(booking);

        assertNotNull(result);
        assertEquals("VOYAGECRAFT10", result.getPromoCode());
        assertEquals(2000.0, result.getDiscountAmount()); // 10% of 20,000 = 2,000
        assertEquals(18000.0, result.getTotalAmount()); // 20,000 - 2,000 = 18,000

        verify(paymentClient).createPayment(any(Payment.class));
    }


    // TEST 17: SAGA COMPENSATING ROLLBACK ON BOOKING CANCELLATION

    @Test
    void testCancelConfirmedBookingWithSagaRollback() {

        Booking booking = new Booking(101L, 2L, "CONFIRMED");
        booking.setBookingId(5L);
        booking.setTripType("PREDEFINED");

        when(repository.findById(5L))
                .thenReturn(Optional.of(booking));

        when(repository.save(any(Booking.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Booking cancelled = service.cancelBooking(5L);

        assertNotNull(cancelled);
        assertEquals("CANCELLED", cancelled.getStatus());

        // Verify saga compensating calls
        verify(paymentClient).refundPaymentByBookingId(5L);
        verify(packageClient).increaseAvailability(2L);
        verify(repository).save(booking);
    }


    // TEST 18: CANCEL ALREADY CANCELLED BOOKING

    @Test
    void testCancelAlreadyCancelledBooking() {

        Booking booking = new Booking(101L, 2L, "CANCELLED");
        booking.setBookingId(5L);

        when(repository.findById(5L))
                .thenReturn(Optional.of(booking));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.cancelBooking(5L)
        );

        assertEquals("Booking is already cancelled", exception.getMessage());
        verify(paymentClient, never()).refundPaymentByBookingId(anyLong());
        verify(packageClient, never()).increaseAvailability(anyLong());
    }

}
