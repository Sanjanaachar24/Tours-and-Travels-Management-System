
import React, { useState } from 'react';
import { useDispatch } from 'react-redux';
import {
  userBook,
  confirmBooking
} from '../../../Redux/API/API';

const BookTour = ({ tourId, isOpen, onClose, ticketsAvailable }) => {
  const [numberOfTickets, setNumberOfTickets] = useState(1);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const dispatch = useDispatch();

  // Load Razorpay checkout script
  const loadRazorpay = () => {
    return new Promise((resolve) => {
      if (window.Razorpay) {
        resolve(true);
        return;
      }

      const script = document.createElement('script');
      script.src = 'https://checkout.razorpay.com/v1/checkout.js';

      script.onload = () => resolve(true);
      script.onerror = () => resolve(false);

      document.body.appendChild(script);
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (numberOfTickets <= 0) {
      setError('Please select at least 1 ticket');
      return;
    }

    if (numberOfTickets > ticketsAvailable) {
      setError(`Only ${ticketsAvailable} tickets are available`);
      return;
    }

    setIsLoading(true);
    setError(null);

    try {
      // Load Razorpay checkout
      const scriptLoaded = await loadRazorpay();

      if (!scriptLoaded) {
        throw new Error('Unable to load Razorpay. Please try again.');
      }

      // Create booking and Razorpay order through backend
      const orderData = await dispatch(
        userBook({ tourId, numberOfTickets })
      ).unwrap();

      if (
        !orderData ||
        !orderData.razorpayOrderId ||
        !orderData.razorpayKeyId ||
        !orderData.bookingId
      ) {
        throw new Error('Unable to create payment order.');
      }

      const options = {
        key: orderData.razorpayKeyId,

        amount: Math.round(Number(orderData.totalAmount) * 100),

        currency: orderData.currency || 'INR',

        name: 'Tours',

        description: 'Tour Booking',

        order_id: orderData.razorpayOrderId,

        handler: async function (paymentResponse) {
          try {
            // Verify payment with backend
            const verificationResponse = await dispatch(
              confirmBooking({
                bookingId: orderData.bookingId,
                razorpay_order_id: paymentResponse.razorpay_order_id,
                razorpay_payment_id: paymentResponse.razorpay_payment_id,
                razorpay_signature: paymentResponse.razorpay_signature
              })
            ).unwrap();

            alert('Payment successful! Your booking is confirmed.');

            onClose();

          } catch (verificationError) {
            console.error('Payment verification error:', verificationError);

            setError(
              typeof verificationError === 'string'
                ? verificationError
                : 'Payment verification failed. Please contact support if money was deducted.'
            );
          } finally {
            setIsLoading(false);
          }
        },

        modal: {
          ondismiss: function () {
            setIsLoading(false);
          }
        },

        theme: {
          color: '#3399cc'
        }
      };

      const razorpay = new window.Razorpay(options);

      razorpay.on('payment.failed', function (response) {
        console.error('Payment failed:', response.error);

        setError(
          response.error.description || 'Payment failed. Please try again.'
        );

        setIsLoading(false);
      });

      razorpay.open();

    } catch (err) {
      console.error('Booking error:', err);

      setError(
        typeof err === 'string'
          ? err
          : err?.message || 'Booking failed. Please try again.'
      );

      setIsLoading(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
      <div className="p-6 bg-white shadow-xl rounded-xl w-96">
        <h2 className="mb-4 text-2xl font-bold text-gray-800">
          Book Tickets
        </h2>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label
              htmlFor="ticketCount"
              className="block mb-2 text-sm font-medium text-gray-700"
            >
              Number of Tickets
            </label>

            <input
              type="number"
              id="ticketCount"
              value={numberOfTickets}
              onChange={(e) => {
                const value = Number(e.target.value);
                setNumberOfTickets(value);
                setError(null);
              }}
              min="1"
              max={ticketsAvailable}
              className="block w-full border-gray-300 rounded-md shadow-sm focus:border-blue-300 focus:ring focus:ring-blue-200 focus:ring-opacity-50"
            />

            <p className="mt-1 text-sm text-gray-500">
              Available tickets: {ticketsAvailable}
            </p>
          </div>

          {error && (
            <div className="p-3 text-red-700 bg-red-100 rounded-md">
              {error}
            </div>
          )}

          <div className="flex space-x-4">
            <button
              type="button"
              onClick={onClose}
              disabled={isLoading}
              className="w-full py-2 text-gray-600 transition-colors border border-gray-300 rounded-md hover:bg-gray-100"
            >
              Cancel
            </button>

            <button
              type="submit"
              disabled={isLoading}
              className={`w-full py-2 text-white rounded-md transition-colors ${
                isLoading
                  ? 'bg-gray-400 cursor-not-allowed'
                  : 'bg-blue-500 hover:bg-blue-600'
              }`}
            >
              {isLoading ? 'Processing...' : 'Book Tickets'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default BookTour;
