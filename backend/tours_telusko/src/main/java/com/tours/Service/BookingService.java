package com.tours.Service;

import com.tours.Entities.Booking;
import com.tours.Entities.Tour;
import com.tours.Entities.Users;
import com.tours.Repo.BookingRepo;
import com.tours.Repo.TourRepo;

import jakarta.transaction.Transactional;

import com.tours.Exception.InsufficientTicketsException;
import com.tours.Exception.BookingNotFoundException;
import com.tours.Exception.PaymentFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepo bookingRepository;

    @Autowired
    private TourRepo tourRepository;

    // Method to create a booking
    public Booking createBooking(Users customer, Long tourId, int numberOfTickets) {
        logger.info("Creating booking for customer: {}, Tour ID: {}, Number of Tickets: {}", customer.getName(), tourId, numberOfTickets);

        Optional<Tour> optionalTour = tourRepository.findById(tourId);
        if (optionalTour.isPresent()) {
            Tour tour = optionalTour.get();

            if (tour.getTicketsAvailable() >= numberOfTickets) {
                double totalPrice = tour.getPrice() * numberOfTickets;
                Booking booking = Booking.builder()
                        .customer(customer)
                        .tour(tour)
                        .numberOfTickets(numberOfTickets)
                        .totalPrice(totalPrice)
                        .paymentStatus(Booking.PaymentStatus.PENDING)
                        .bookingDate(new Date())
                        .isBookingConfirmed(false)
                        .build();

                logger.debug("Booking created with details: {}", booking);
                return bookingRepository.save(booking);
            } else {
                logger.error("Insufficient tickets available for Tour ID: {}", tourId);
                throw new InsufficientTicketsException("Not enough tickets available.");
            }
        } else {
            logger.error("Tour not found for ID: {}", tourId);
            throw new BookingNotFoundException("Tour not found.");
        }
    }

    // Confirm booking after payment

@Transactional
public Booking confirmBooking(Long bookingId, String paymentId) {

    logger.info("Confirming booking ID: {}", bookingId);

    Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                    new BookingNotFoundException("Booking not found."));

    if (booking.getPaymentStatus() != Booking.PaymentStatus.PENDING) {
        throw new PaymentFailedException(
                "Booking is already processed.");
    }

    Tour tour = booking.getTour();

    if (!booking.checkAvailability()) {
        throw new InsufficientTicketsException(
                "Not enough tickets available.");
    }

    booking.setPaymentStatus(Booking.PaymentStatus.SUCCESS);
    booking.setPaymentTransactionId(paymentId);

    booking.confirmBooking();

    tourRepository.save(tour);

    return bookingRepository.save(booking);
}

public Booking updateRazorpayOrderId(Long bookingId, String razorpayOrderId) {

    Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                    new BookingNotFoundException("Booking not found."));

    booking.setRazorpayOrderId(razorpayOrderId);

    return bookingRepository.save(booking);
}

public Booking getBookingById(Long bookingId) {

    return bookingRepository.findById(bookingId)
            .orElseThrow(() ->
                    new BookingNotFoundException("Booking not found."));
}




    // Get ticket summary per tour
    public List<Map<String, Object>> getTicketSummaryPerTour() {
        logger.info("Generating ticket summary per tour");
        List<Tour> tours = tourRepository.findAll();
        List<Map<String, Object>> summary = tours.stream().map(tour -> {
            int ticketsSold = Optional.ofNullable(
                    bookingRepository.countTicketsSoldForTourWithSuccessfulPayment(tour.getId(),
                            Booking.PaymentStatus.SUCCESS)
            ).orElse(0);

            Map<String, Object> tourSummary = new HashMap<>();
            tourSummary.put("tourId", tour.getId());
            tourSummary.put("tourName", tour.getTourName());
            tourSummary.put("ticketsSold", ticketsSold);
            tourSummary.put("ticketsAvailable", tour.getTicketsAvailable());
            tourSummary.put("totalRevenue", ticketsSold * tour.getPrice());

            logger.debug("Summary for Tour ID {}: {}", tour.getId(), tourSummary);
            return tourSummary;
        }).toList();

        logger.info("Ticket summary generation completed");
        return summary;
    }

    // Get detailed booking and customer data for a specific tour
    public Map<String, Object> getTourDetailsWithBookings(Long tourId) {
        logger.info("Fetching tour details with bookings for Tour ID: {}", tourId);

        Optional<Tour> optionalTour = tourRepository.findById(tourId);
        if (optionalTour.isPresent()) {
            Tour tour = optionalTour.get();

            List<Booking> bookings = bookingRepository.findByTourIdAndPaymentStatus(
                    tourId, Booking.PaymentStatus.SUCCESS);

            int ticketsSold = Optional.ofNullable(
                    bookingRepository.countTicketsSoldForTourWithSuccessfulPayment(tour.getId(),
                            Booking.PaymentStatus.SUCCESS)
            ).orElse(0);

            List<Map<String, Object>> bookingDetails = bookings.stream().map(booking -> {
                Map<String, Object> bookingInfo = new HashMap<>();
                bookingInfo.put("bookingId", booking.getBookingId());
                bookingInfo.put("customerName", booking.getCustomer().getName());
                bookingInfo.put("customerEmail", booking.getCustomer().getEmail());
                bookingInfo.put("numberOfTickets", booking.getNumberOfTickets());
                bookingInfo.put("totalPrice", booking.getTotalPrice());
                bookingInfo.put("bookingDate", booking.getBookingDate());
                bookingInfo.put("paymentStatus", booking.getPaymentStatus());
                return bookingInfo;
            }).toList();

            Map<String, Object> tourDetails = new HashMap<>();
            tourDetails.put("tourId", tour.getId());
            tourDetails.put("tourName", tour.getTourName());
            tourDetails.put("tourDescription", tour.getTourDescription());
            tourDetails.put("ticketsSold", ticketsSold);
            tourDetails.put("bookings", bookingDetails);

            logger.debug("Tour details with bookings for Tour ID {}: {}", tourId, tourDetails);
            return tourDetails;
        } else {
            logger.error("Tour not found for ID: {}", tourId);
            return null;
        }
    }

    // Filter tours based on criteria
    public List<Tour> filterTours(String country, String lodgingType, String transportType, Double minPrice, Double maxPrice) {
        logger.info("Filtering tours with criteria - Country: {}, Lodging: {}, Transport: {}, Min Price: {}, Max Price: {}",
                country, lodgingType, transportType, minPrice, maxPrice);

        return bookingRepository.filterTours(country, lodgingType, transportType, minPrice, maxPrice);
    }

    //To delete associated bookings, if any tour gets delete
    public void deleteBookingsByTourId(Long tourId) {
        logger.info("Deleting all bookings for Tour ID: {}", tourId);
        List<Booking> bookings = bookingRepository.findByTourId(tourId);
        bookingRepository.deleteAll(bookings);
        logger.info("Successfully deleted {} bookings for Tour ID: {}", bookings.size(), tourId);
    }
    
 // Fetch all bookings for a specific customer
    public List<Map<String, Object>> getCustomerBookings(Long customerId) {

        List<Booking> bookings =
                bookingRepository.findByCustomer_IdOrderByBookingDateDesc(customerId);

        return bookings.stream().map(booking -> {

            Map<String, Object> bookingDetails = new HashMap<>();

            bookingDetails.put("bookingId", booking.getBookingId());
            bookingDetails.put("tourId", booking.getTour().getId());
            bookingDetails.put("tourName", booking.getTour().getTourName());
            bookingDetails.put("numberOfTickets", booking.getNumberOfTickets());
            bookingDetails.put("totalPrice", booking.getTotalPrice());
            bookingDetails.put("bookingDate", booking.getBookingDate());
            bookingDetails.put("paymentStatus", booking.getPaymentStatus());
            bookingDetails.put("bookingConfirmed", booking.isBookingConfirmed());
            bookingDetails.put("paymentTransactionId", booking.getPaymentTransactionId());

            return bookingDetails;

        }).toList();
    }
}
