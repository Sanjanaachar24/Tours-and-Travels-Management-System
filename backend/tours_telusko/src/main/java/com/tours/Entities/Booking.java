
package com.tours.Entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "booking")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tour_id", referencedColumnName = "id", nullable = false)
    private Tour tour;

    private int numberOfTickets;

    private Double totalPrice;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Temporal(TemporalType.TIMESTAMP)
    private Date bookingDate;

    private boolean isBookingConfirmed;

    private String paymentTransactionId;

    // Razorpay order ID created by the backend
    private String razorpayOrderId;

    public enum PaymentStatus {
        SUCCESS,
        PENDING,
        FAILED
    }

    // Check whether enough tickets are available
    public boolean checkAvailability() {
        return tour != null
                && numberOfTickets > 0
                && tour.getTicketsAvailable() >= numberOfTickets;
    }

    // Confirm booking after successful payment
    public void confirmBooking() {
        if (paymentStatus == PaymentStatus.SUCCESS && checkAvailability()) {
            tour.setTicketsAvailable(
                    tour.getTicketsAvailable() - numberOfTickets
            );
            this.isBookingConfirmed = true;
        } else {
            this.isBookingConfirmed = false;
        }
    }

    // Handle payment failure
    public void handlePaymentFailure(String reason) {
        this.paymentStatus = PaymentStatus.FAILED;
        this.isBookingConfirmed = false;
    }
}
