
package com.travello.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.travello.client.PackageClient;
import com.travello.client.PaymentClient;
import com.travello.dto.PackageDestination;
import com.travello.dto.Payment;
import com.travello.dto.TravelPackage;
import com.travello.entity.Booking;
import com.travello.entity.BookingDestination;
import com.travello.repository.BookingRepository;

@Service
public class BookingService {

    private final BookingRepository repository;
    private final PaymentClient paymentClient;
    private final PackageClient packageClient;

    public BookingService(
            BookingRepository repository,
            PaymentClient paymentClient,
            PackageClient packageClient) {

        this.repository = repository;
        this.paymentClient = paymentClient;
        this.packageClient = packageClient;
    }

    public List<Booking> getAllBookings() {
        return repository.findAll();
    }

    public Booking getBookingById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Booking not found: " + id));
    }

    public List<Booking> getBookingsByUserId(Long userId) {
        return repository.findByUserId(userId);
    }

    public Booking createBooking(Booking booking) {

        String tripType = booking.getTripType();

        if (tripType == null || tripType.isBlank()) {
            tripType = booking.getPackageId() != null
                    ? "PREDEFINED" : "CUSTOM";
        }

        tripType = tripType.toUpperCase();

        double packagePrice = 0.0;

        if (tripType.equals("PREDEFINED")) {

            if (booking.getPackageId() == null) {
                throw new RuntimeException(
                        "Package ID is required for predefined trips");
            }

            TravelPackage travelPackage =
                    packageClient.getPackageById(booking.getPackageId());

            if (travelPackage.getAvailability() == null ||
                    travelPackage.getAvailability() <= 0) {
                throw new RuntimeException("Package is not available");
            }

            packagePrice = travelPackage.getPrice() == null
                    ? 0.0 : travelPackage.getPrice();

            // Copy the package itinerary from Package Service.
            List<BookingDestination> requestedDestinations =
                    booking.getDestinations() == null
                    ? new ArrayList<>()
                    : new ArrayList<>(booking.getDestinations());

            List<BookingDestination> packageDestinations =
                    new ArrayList<>();

            if (travelPackage.getDestinations() != null) {

                for (PackageDestination destination :
                        travelPackage.getDestinations()) {

                    BookingDestination bd =
                            new BookingDestination();

                    bd.setDestinationName(
                            destination.getDestinationName());

                    bd.setSequenceNumber(
                            destination.getSequenceNumber());

                    // Convert package day numbers into actual dates.
                    if (booking.getCheckIn() != null) {

                        if (destination.getArrivalDay() != null) {
                            bd.setArrivalDate(
                                booking.getCheckIn().plusDays(
                                    destination.getArrivalDay() - 1
                                )
                            );
                        }

                        if (destination.getDepartureDay() != null) {
                            bd.setDepartureDate(
                                booking.getCheckIn().plusDays(
                                    destination.getDepartureDay() - 1
                                )
                            );
                        }
                    }

                    // Preserve hotel and flight selections, if supplied.
                    for (BookingDestination requested :
                            requestedDestinations) {

                        if (requested.getSequenceNumber() != null &&
                            requested.getSequenceNumber().equals(
                                destination.getSequenceNumber())) {

                            bd.setHotelName(requested.getHotelName());
                            bd.setHotelPrice(requested.getHotelPrice());
                            bd.setFlightNumber(requested.getFlightNumber());
                            bd.setFlightAirline(requested.getFlightAirline());
                            bd.setFlightPrice(requested.getFlightPrice());

                            break;
                        }
                    }

                    packageDestinations.add(bd);
                }
            }

            booking.setDestinations(packageDestinations);

        } else if (tripType.equals("CUSTOM")) {

            booking.setPackageId(null);

            if (booking.getDestinations() == null ||
                    booking.getDestinations().isEmpty()) {
                throw new RuntimeException(
                        "At least one destination is required");
            }

        } else {
            throw new RuntimeException(
                    "Trip type must be PREDEFINED or CUSTOM");
        }

        booking.setTripType(tripType);

        // Calculate hotel and flight costs for all destinations.
        double destinationHotelTotal = 0.0;
        double destinationFlightTotal = 0.0;

        boolean hasDestinationCosts = false;

        if (booking.getDestinations() != null) {

            for (BookingDestination destination :
                    booking.getDestinations()) {

                if (destination.getHotelPrice() != null) {
                    destinationHotelTotal +=
                            destination.getHotelPrice();
                    hasDestinationCosts = true;
                }

                if (destination.getFlightPrice() != null) {
                    destinationFlightTotal +=
                            destination.getFlightPrice();
                    hasDestinationCosts = true;
                }

                // Set the parent booking reference.
                destination.setBooking(booking);
            }
        }

        // Use legacy booking-level prices only when no
        // destination-level costs were supplied.
        if (!hasDestinationCosts) {

            destinationHotelTotal =
                    booking.getHotelPrice() == null
                    ? 0.0 : booking.getHotelPrice();

            destinationFlightTotal =
                    booking.getFlightPrice() == null
                    ? 0.0 : booking.getFlightPrice();
        }

        // Seasonal Campaign Promo Code Discount Engine
        double discount = 0.0;
        if (booking.getPromoCode() != null && !booking.getPromoCode().isBlank()) {
            String code = booking.getPromoCode().trim().toUpperCase();
            if ("VOYAGECRAFT10".equals(code)) {
                discount = (packagePrice + destinationHotelTotal + destinationFlightTotal) * 0.10;
            } else if ("WINTER2026".equals(code)) {
                discount = 2000.0;
            } else if ("WELCOME500".equals(code)) {
                discount = 500.0;
            }
            booking.setPromoCode(code);
        }
        booking.setDiscountAmount(discount);

        double totalAmount = Math.max(0.0, (packagePrice
                + destinationHotelTotal
                + destinationFlightTotal) - discount);

        booking.setTotalAmount(totalAmount);
        booking.setStatus("PENDING");

        // Save one booking with all its destinations.
        Booking savedBooking = repository.save(booking);

        // Create one payment for the complete trip.
        Payment payment = new Payment(
                savedBooking.getBookingId(),
                savedBooking.getUserId(),
                totalAmount,
                "PENDING"
        );

        paymentClient.createPayment(payment);

        return savedBooking;
    }

    public Booking updateBooking(Long id, Booking updatedBooking) {

        Booking existing = getBookingById(id);

        existing.setPackageId(updatedBooking.getPackageId());
        existing.setTripType(updatedBooking.getTripType());
        existing.setCheckIn(updatedBooking.getCheckIn());
        existing.setCheckOut(updatedBooking.getCheckOut());
        existing.setAdults(updatedBooking.getAdults());
        existing.setChildren(updatedBooking.getChildren());
        existing.setHotelName(updatedBooking.getHotelName());
        existing.setHotelPrice(updatedBooking.getHotelPrice());
        existing.setFlightNumber(updatedBooking.getFlightNumber());
        existing.setFlightAirline(updatedBooking.getFlightAirline());
        existing.setFlightPrice(updatedBooking.getFlightPrice());
        existing.setTotalAmount(updatedBooking.getTotalAmount());

        if (updatedBooking.getDestinations() != null) {
            existing.setDestinations(
                    updatedBooking.getDestinations());
        }

        return repository.save(existing);
    }

    public void deleteBooking(Long id) {
        repository.deleteById(id);
    }

    public Booking processPaymentSuccess(Long bookingId) {

        Booking booking = getBookingById(bookingId);

        Payment payment =
                paymentClient.markPaymentSuccessByBookingId(bookingId);

        if (payment == null ||
                !"SUCCESS".equalsIgnoreCase(payment.getStatus())) {

            throw new RuntimeException(
                    "Payment was not successful");
        }

        // Reduce availability only for predefined packages.
        if ("PREDEFINED".equalsIgnoreCase(booking.getTripType())
                && booking.getPackageId() != null) {

            packageClient.decreaseAvailability(
                    booking.getPackageId());
        }

        booking.setStatus("CONFIRMED");

        return repository.save(booking);
    }

    public Booking cancelBooking(Long bookingId) {

        Booking booking = getBookingById(bookingId);

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new RuntimeException("Booking is already cancelled");
        }

        // If booking was confirmed and paid, execute compensating saga rollback
        if ("CONFIRMED".equalsIgnoreCase(booking.getStatus())) {

            // Step 1: Refund payment in Payment Service
            paymentClient.refundPaymentByBookingId(bookingId);

            // Step 2: Restitute package capacity in Package Service
            if ("PREDEFINED".equalsIgnoreCase(booking.getTripType())
                    && booking.getPackageId() != null) {
                packageClient.increaseAvailability(booking.getPackageId());
            }
        }

        booking.setStatus("CANCELLED");
        return repository.save(booking);
    }
}
