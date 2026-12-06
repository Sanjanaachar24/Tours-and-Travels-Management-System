import React, { useEffect, useState } from "react";
import { Header, Footer } from "../../Reusable/Banner";
import { MapPin, CalendarDays, Ticket, IndianRupee } from "lucide-react";

const MyBookings = () => {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const baseUrl = import.meta.env.VITE_BASE_URL;

  useEffect(() => {
    const fetchMyBookings = async () => {
      try {
        const token = localStorage.getItem("token");

        const response = await fetch(
          baseUrl + "/customer/myBookings",
          {
            method: "GET",
            headers: {
              Accept: "application/json",
              Authorization: "Bearer " + token,
            },
          }
        );

        if (!response.ok) {
          throw new Error(
            response.status === 401
              ? "Please log in again to view your bookings."
              : "Unable to fetch your bookings."
          );
        }

        const data = await response.json();
        setBookings(data.bookings || []);
      } catch (err) {
        console.error("Error fetching bookings:", err);
        setError(err.message || "Something went wrong.");
      } finally {
        setLoading(false);
      }
    };

    fetchMyBookings();
  }, [baseUrl]);

  const formatPrice = (price) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(price || 0);

  const formatDate = (date) => {
    if (!date) return "Not available";

    return new Date(date).toLocaleDateString("en-IN", {
      day: "numeric",
      month: "long",
      year: "numeric",
    });
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <Header />

      <div className="pt-28 pb-12 px-4 md:px-10">
        <div className="max-w-6xl mx-auto">
          <h1 className="text-3xl font-bold text-gray-800 mb-2">
            My Bookings
          </h1>

          <p className="text-gray-600 mb-8">
            View and track all your tour bookings.
          </p>

          {loading ? (
            <div className="text-center py-16 text-gray-600">
              Loading your bookings...
            </div>
          ) : error ? (
            <div className="bg-red-100 text-red-700 p-4 rounded-lg">
              {error}
            </div>
          ) : bookings.length === 0 ? (
            <div className="bg-white rounded-xl shadow p-10 text-center">
              <Ticket className="mx-auto mb-4 text-gray-400" size={48} />

              <h2 className="text-xl font-semibold text-gray-800">
                No bookings yet
              </h2>

              <p className="text-gray-500 mt-2">
                You haven't booked any tours yet. Explore our tours and start
                planning your next trip!
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {bookings.map((booking) => (
                <div
                  key={booking.bookingId}
                  className="bg-white rounded-xl shadow-md p-6 hover:shadow-lg transition-shadow"
                >
                  <h2 className="text-xl font-bold text-gray-800 mb-4">
                    {booking.tourName || "Tour"}
                  </h2>

                  <div className="space-y-3 text-gray-600">
                    <p className="flex items-center gap-2">
                      <MapPin size={18} />
                      Tour ID: {booking.tourId}
                    </p>

                    <p className="flex items-center gap-2">
                      <Ticket size={18} />
                      Tickets: {booking.numberOfTickets}
                    </p>

                    <p className="flex items-center gap-2">
                      <IndianRupee size={18} />
                      Total: {formatPrice(booking.totalPrice)}
                    </p>

                    <p className="flex items-center gap-2">
                      <CalendarDays size={18} />
                      Booking Date: {formatDate(booking.bookingDate)}
                    </p>
                  </div>

                  <div className="border-t mt-5 pt-4 flex flex-wrap justify-between gap-3">
                    <span className="text-sm">
                      Payment:{" "}
                      <strong>{booking.paymentStatus}</strong>
                    </span>

                    <span
                      className={
                        "text-sm font-semibold " +
                        (booking.bookingConfirmed
                          ? "text-green-600"
                          : "text-orange-500")
                      }
                    >
                      {booking.bookingConfirmed
                        ? "Booking Confirmed"
                        : "Not Confirmed"}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <Footer />
    </div>
  );
};

export default MyBookings;