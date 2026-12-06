
package com.tours.Controller;

import com.razorpay.Order;
import com.razorpay.Utils;
import com.razorpay.RazorpayClient;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

import com.tours.Entities.Booking;
import com.tours.Entities.Tour;
import com.tours.Entities.Users;
import com.tours.Repo.UserRepo;
import com.tours.Service.BookingService;
import com.tours.Service.TourService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Booking Controller", description = "Manage bookings, payments, and tours for customers and admins.")
public class BookingController {

	@Autowired
	private UserRepo userRepo;

	@Autowired
	private TourService tourService;

	@Autowired
	private BookingService bookingService;

	@Value("${razorpay.key.id}")
	private String razorpayKeyId;

	@Value("${razorpay.key.secret}")
	private String razorpayKeySecret;

	private RazorpayClient getRazorpayClient() throws Exception {
		return new RazorpayClient(razorpayKeyId, razorpayKeySecret);
	}

	private Users getLoggedInUser() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == null) {
			return null;
		}

		Object principal = authentication.getPrincipal();

		if (!(principal instanceof UserDetails)) {
			return null;
		}

		UserDetails userDetails = (UserDetails) principal;

		return userRepo.getUserByEmail(userDetails.getUsername());
	}

	@Operation(summary = "Get all available tours", description = "Fetches all tours available for booking.")
	@GetMapping("customer/tours")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<?> getAllTours() {

		Users loggedInUser = getLoggedInUser();

		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
		}

		List<Tour> tours = tourService.getAllToursWithDetails();

		return ResponseEntity.ok(Map.of("message", "User: " + loggedInUser.getEmail() + " is viewing the tours.",
				"availableTours", tours));
	}

	@Operation(summary = "Get tour by ID", description = "Fetches details of a specific tour by its ID.")
	@GetMapping("customer/tours/{id}")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<?> getTourById(@PathVariable Long id) {

		Users loggedInUser = getLoggedInUser();

		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "User is not logged in."));
		}

		return tourService.getTourById(id)
				.map(tour -> ResponseEntity.ok(Map.of("message",
						"User: " + loggedInUser.getEmail() + " is viewing the tour.", "tourDetails", tour)))
				.orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("message", "Tour not found with ID: " + id)));
	}

	@Operation(summary = "Create Razorpay order", description = "Creates a Razorpay order for booking a tour.")
	@PostMapping("customer/create-payment-intent/{tourId}")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<?> createPaymentIntent(@PathVariable Long tourId, @RequestParam int numberOfTickets) {

		Users loggedInUser = getLoggedInUser();

		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
		}

		if (numberOfTickets <= 0) {
			return ResponseEntity.badRequest().body(Map.of("error", "Number of tickets must be greater than zero."));
		}

		try {
			// Create a preliminary booking
			Booking preliminaryBooking = bookingService.createBooking(loggedInUser, tourId, numberOfTickets);

			// Convert rupees into paise
			long amountInPaise = BigDecimal.valueOf(preliminaryBooking.getTotalPrice())
					.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();

			if (amountInPaise <= 0) {
				return ResponseEntity.badRequest().body(Map.of("error", "Invalid booking amount."));
			}

			// Prepare Razorpay order details
			JSONObject orderRequest = new JSONObject();
			orderRequest.put("amount", amountInPaise);
			orderRequest.put("currency", "INR");
			orderRequest.put("receipt", "booking_" + preliminaryBooking.getBookingId());

			// Create Razorpay order
			RazorpayClient razorpayClient = getRazorpayClient();
			Order order = razorpayClient.orders.create(orderRequest);
			bookingService.updateRazorpayOrderId(preliminaryBooking.getBookingId(), order.get("id"));

			return ResponseEntity.ok(Map.of("razorpayOrderId", order.get("id"), "razorpayKeyId", razorpayKeyId,
					"bookingId", preliminaryBooking.getBookingId(), "totalAmount", preliminaryBooking.getTotalPrice(),
					"currency", "INR"));

		} catch (Exception e) {
			e.printStackTrace();

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
					Map.of("error", e.getMessage() != null ? e.getMessage() : "Unable to create Razorpay order."));
		}
	}

	@Operation(summary = "Filter tours", description = "Filters tours based on specified criteria.")
	@GetMapping("customer/filterTours")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<?> filterTours(@RequestParam(required = false) String country,
			@RequestParam(required = false) String lodgingType, @RequestParam(required = false) String transportType,
			@RequestParam(required = false) Double minPrice, @RequestParam(required = false) Double maxPrice) {

		Users loggedInUser = getLoggedInUser();

		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
		}

		List<Tour> filteredTours = bookingService.filterTours(country, lodgingType, transportType, minPrice, maxPrice);

		return ResponseEntity.ok(
		        Map.of(
		                "message", filteredTours.isEmpty()
		                        ? "No matching tours found."
		                        : "Filtered tours fetched successfully.",
		                "filteredTours", filteredTours
		        )
		);
	}

	@Operation(summary = "Get ticket summary", description = "Fetches ticket sales summary for each tour.")
	@GetMapping("admin/tourTicketSummary")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> getTicketSummaryPerTour() {

		Users loggedInUser = getLoggedInUser();

		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
		}

		try {
			List<Map<String, Object>> ticketSummary = bookingService.getTicketSummaryPerTour();

			return ResponseEntity.ok(Map.of("message",
					"Admin: " + loggedInUser.getEmail() + " is viewing ticket summary.", "summary", ticketSummary));

		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@Operation(summary = "Get tour details with bookings", description = "Fetches tour and associated booking details.")
	@GetMapping("admin/tourDetails/{tourId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> getTourDetailsWithBookings(@PathVariable Long tourId) {

		Users loggedInUser = getLoggedInUser();

		if (loggedInUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
		}

		try {
			Map<String, Object> tourDetails = bookingService.getTourDetailsWithBookings(tourId);

			if (tourDetails != null) {
				return ResponseEntity.ok(Map.of("message",
						"Admin: " + loggedInUser.getEmail() + " is viewing tour details.", "details", tourDetails));
			}

			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Tour not found with ID: " + tourId));

		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@PostMapping("/customer/verify-payment")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> paymentDetails) {

		try {
			Users loggedInUser = getLoggedInUser();

			if (loggedInUser == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User is not logged in."));
			}

			Long bookingId = Long.valueOf(paymentDetails.get("bookingId"));

			String razorpayOrderId = paymentDetails.get("razorpay_order_id");

			String razorpayPaymentId = paymentDetails.get("razorpay_payment_id");

			String razorpaySignature = paymentDetails.get("razorpay_signature");

			if (razorpayOrderId == null || razorpayPaymentId == null || razorpaySignature == null) {
				return ResponseEntity.badRequest().body(Map.of("error", "Payment details are missing."));
			}

			Booking booking = bookingService.getBookingById(bookingId);

			// Ensure this booking belongs to the logged-in customer
			if (!booking.getCustomer().getEmail().equals(loggedInUser.getEmail())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body(Map.of("error", "You cannot access this booking."));
			}

			if (!razorpayOrderId.equals(booking.getRazorpayOrderId())) {
				return ResponseEntity.badRequest().body(Map.of("error", "Invalid Razorpay order ID."));
			}

			if (booking.getPaymentStatus() != Booking.PaymentStatus.PENDING) {
				return ResponseEntity.badRequest().body(Map.of("error", "Booking is already processed."));
			}

			JSONObject options = new JSONObject();
			options.put("razorpay_order_id", booking.getRazorpayOrderId());
			options.put("razorpay_payment_id", razorpayPaymentId);
			options.put("razorpay_signature", razorpaySignature);

			boolean isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);

			if (!isValid) {
				return ResponseEntity.badRequest().body(Map.of("error", "Payment verification failed."));
			}

			Booking confirmedBooking = bookingService.confirmBooking(bookingId, razorpayPaymentId);

			return ResponseEntity.ok(Map.of("message", "Payment verified and booking confirmed.", "bookingId",
					confirmedBooking.getBookingId(), "paymentStatus", confirmedBooking.getPaymentStatus().toString()));

		} catch (Exception e) {
			e.printStackTrace();

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Unable to verify payment."));
		}
	}
	@Operation(
		    summary = "Get customer bookings",
		    description = "Fetches all bookings belonging to the logged-in customer."
		)
		@GetMapping("/customer/myBookings")
		@PreAuthorize("hasRole('CUSTOMER')")
		public ResponseEntity<?> getCustomerBookings() {

		    Users loggedInUser = getLoggedInUser();

		    if (loggedInUser == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
		                .body(Map.of("message", "User is not logged in."));
		    }

		    try {
		        List<Map<String, Object>> bookings =
		        		bookingService.getCustomerBookings((long) loggedInUser.getId());

		        return ResponseEntity.ok(
		                Map.of(
		                    "message", "Customer bookings fetched successfully.",
		                    "bookings", bookings
		                )
		        );

		    } catch (Exception e) {
		        e.printStackTrace();

		        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
		                .body(Map.of("message", "Unable to fetch customer bookings."));
		    }
		}

}
