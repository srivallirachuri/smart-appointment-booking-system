import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import "./Services.css";

function Services() {
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [selectedService, setSelectedService] = useState(null);
  const [selectedDate, setSelectedDate] = useState("");
  const [slots, setSlots] = useState([]);
  const [selectedSlot, setSelectedSlot] = useState(null);

  const [bookingLoading, setBookingLoading] = useState(false);
  const [message, setMessage] = useState("");

  const today = new Date();
  const minDate = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}-${String(today.getDate()).padStart(2, "0")}`;

  useEffect(() => {
    api
      .get("/services")
      .then((response) => {
        setServices(response.data);
      })
      .catch((err) => {
        console.error(err);
        setError("Unable to load services.");
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  function handleSelectService(service) {
    setSelectedService(service);
    setSelectedDate("");
    setSlots([]);
    setSelectedSlot(null);
    setMessage("");
  }

  async function handleDateChange(date) {
    setSelectedDate(date);
    setSlots([]);
    setSelectedSlot(null);
    setMessage("");

    if (!date || !selectedService) return;

    try {
      const response = await api.get(
        `/availability/provider/${selectedService.providerId}`,
        { params: { date } },
      );

      setSlots(response.data);
    } catch (err) {
      console.error("Availability error:", err);
      setMessage("Unable to load available slots.");
    }
  }

  async function handleBooking() {
    const customerId = localStorage.getItem("userId");

    if (!localStorage.getItem("token") || !customerId) {
      setMessage("Please log in before booking.");
      return;
    }

    if (!selectedSlot) {
      setMessage("Please select an available time slot.");
      return;
    }

    try {
      setBookingLoading(true);
      setMessage("");

      const response = await api.post("/appointments", {
        customerId: Number(customerId),
        serviceId: selectedService.serviceId,
        availabilityId: selectedSlot.availabilityId,
      });

      setMessage("Appointment booked successfully!");
      console.log("Booking confirmation:", response.data);

      setSlots((previousSlots) =>
        previousSlots.filter(
          (slot) => slot.availabilityId !== selectedSlot.availabilityId,
        ),
      );

      setSelectedSlot(null);
    } catch (err) {
      console.error("Booking error:", err);

      if (err.response) {
        setMessage(
          err.response.data.message ||
            err.response.data.detail ||
            "Booking failed.",
        );
      } else {
        setMessage("Unable to connect to the backend.");
      }
    } finally {
      setBookingLoading(false);
    }
  }

  return (
    <div className="services-container">
      <div className="services-header">
        <div className="services-heading">
          <h1>Available Services</h1>
          <Link to="/my-appointments" className="my-appointments-button">
            My Appointments
          </Link>
        </div>

        <div className="services-actions">
          <LogoutButton />
        </div>
      </div>

      {loading && <h2>Loading services...</h2>}

      {error && <p>{error}</p>}

      {!loading && !error && (
        <>
          <div className="services-list">
            {services.map((service) => (
              <div className="service-card" key={service.serviceId}>
                <h2>{service.serviceName}</h2>
                <p>{service.description}</p>
                <p>Price: ₹{service.price}</p>
                <p>Duration: {service.durationMinutes} minutes</p>

                <button onClick={() => handleSelectService(service)}>
                  Book Appointment
                </button>
              </div>
            ))}
          </div>

          {selectedService && (
            <div className="booking-section">
              <h2>Book {selectedService.serviceName}</h2>

              <label>Select Appointment Date:</label>

              <input
                type="date"
                min={minDate}
                value={selectedDate}
                onChange={(e) => handleDateChange(e.target.value)}
              />

              {selectedDate && (
                <div>
                  <h3>Available Time Slots</h3>

                  {slots.length === 0 ? (
                    <p>No available slots for this date.</p>
                  ) : (
                    slots.map((slot) => (
                      <button
                        key={slot.availabilityId}
                        onClick={() => setSelectedSlot(slot)}
                        style={{
                          margin: "5px",
                          backgroundColor:
                            selectedSlot?.availabilityId === slot.availabilityId
                              ? "lightgreen"
                              : "white",
                        }}
                      >
                        {slot.startTime} - {slot.endTime}
                      </button>
                    ))
                  )}
                </div>
              )}

              {selectedSlot && (
                <p>
                  Selected slot: {selectedSlot.startTime} -{" "}
                  {selectedSlot.endTime}
                </p>
              )}

              <button
                onClick={handleBooking}
                disabled={!selectedSlot || bookingLoading}
              >
                {bookingLoading ? "Booking..." : "Confirm Booking"}
              </button>

              {message && <p>{message}</p>}
            </div>
          )}
        </>
      )}
    </div>
  );
}

export default Services;
