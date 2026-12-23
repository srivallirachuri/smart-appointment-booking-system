import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import "./MyAppointments.css";

function MyAppointments() {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [cancellingId, setCancellingId] = useState(null);

  const customerId = localStorage.getItem("userId");

  async function loadAppointments() {
    try {
      setLoading(true);
      setError("");

      const response = await api.get(`/appointments/customer/${customerId}`);

      setAppointments(response.data);
    } catch (err) {
      console.error(err);
      setError("Unable to load appointments.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (customerId) {
      loadAppointments();
    } else {
      setError("Please log in to view your appointments.");
      setLoading(false);
    }
  }, [customerId]);

  async function handleCancel(appointmentId) {
    if (!window.confirm("Are you sure you want to cancel this appointment?")) {
      return;
    }

    try {
      setCancellingId(appointmentId);
      setMessage("");
      setError("");

      await api.put(`/appointments/${appointmentId}/cancel`);

      setMessage("Appointment cancelled successfully!");

      await loadAppointments();
    } catch (err) {
      setError(
        err.response?.data?.message ||
          err.response?.data?.detail ||
          "Unable to cancel appointment.",
      );
    } finally {
      setCancellingId(null);
    }
  }

  return (
    <div className="appointments-page">
      <header className="appointments-header">
        <div>
          <h1>My Appointments</h1>
          <p>View and manage your bookings.</p>
        </div>

        <div className="appointments-actions">
          <Link to="/services" className="back-link">
            Browse Services
          </Link>
          <LogoutButton />
        </div>
      </header>

      {message && <p className="appointment-success">{message}</p>}

      {error && <p className="appointment-error">{error}</p>}

      {loading && <p>Loading appointments...</p>}

      {!loading && !error && appointments.length === 0 && (
        <div className="empty-appointments">
          <h2>No Appointments Yet</h2>
          <p>You haven't booked any services yet.</p>
          <Link to="/services" className="browse-button">
            Explore Services
          </Link>
        </div>
      )}

      {!loading && appointments.length > 0 && (
        <div className="appointment-list">
          {appointments.map((appointment) => (
            <div className="appointment-card" key={appointment.appointmentId}>
              <div className="appointment-card-top">
                <h2>{appointment.serviceName}</h2>

                <span className={`status ${appointment.status.toLowerCase()}`}>
                  {appointment.status}
                </span>
              </div>

              <p>
                <strong>Appointment ID:</strong> {appointment.appointmentId}
              </p>

              <p>
                <strong>Date:</strong> {appointment.appointmentDate}
              </p>

              <p>
                <strong>Time:</strong> {appointment.startTime} -{" "}
                {appointment.endTime}
              </p>

              <p>
                <strong>Provider:</strong> {appointment.providerId}
              </p>

              {appointment.status === "BOOKED" && (
                <button
                  className="cancel-button"
                  disabled={cancellingId === appointment.appointmentId}
                  onClick={() => handleCancel(appointment.appointmentId)}
                >
                  {cancellingId === appointment.appointmentId
                    ? "Cancelling..."
                    : "Cancel Appointment"}
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default MyAppointments;
