import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import "./AdminAppointments.css";

function AdminAppointments() {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");

  useEffect(() => {
    async function loadAppointments() {
      try {
        const response = await api.get("/appointments");
        setAppointments(response.data);
      } catch (err) {
        setError("Unable to load appointments.");
      } finally {
        setLoading(false);
      }
    }

    loadAppointments();
  }, []);

  const filteredAppointments =
    statusFilter === "ALL"
      ? appointments
      : appointments.filter(
          (appointment) => appointment.status === statusFilter,
        );

  return (
    <div className="admin-appointments-page">
      <header className="admin-appointments-header">
        <div>
          <h1>Appointment Management</h1>
          <p>Monitor all customer bookings and appointment statuses.</p>
        </div>
        <LogoutButton />
      </header>

      <Link to="/admin-dashboard" className="admin-back-link">
        Back to Dashboard
      </Link>

      <div className="admin-appointments-toolbar">
        <h2>All Appointments</h2>

        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
        >
          <option value="ALL">All Appointments</option>
          <option value="BOOKED">Booked</option>
          <option value="CANCELLED">Cancelled</option>
          <option value="COMPLETED">Completed</option>
        </select>
      </div>

      {loading && <p>Loading appointments...</p>}

      {error && <p className="admin-error">{error}</p>}

      {!loading && !error && (
        <div className="admin-appointments-table-wrapper">
          <table className="admin-appointments-table">
            <thead>
              <tr>
                <th>Appointment ID</th>
                <th>Customer</th>
                <th>Service</th>
                <th>Provider ID</th>
                <th>Date</th>
                <th>Time</th>
                <th>Status</th>
              </tr>
            </thead>

            <tbody>
              {filteredAppointments.length === 0 ? (
                <tr>
                  <td colSpan="7">No appointments found.</td>
                </tr>
              ) : (
                filteredAppointments.map((appointment) => (
                  <tr key={appointment.appointmentId}>
                    <td>{appointment.appointmentId}</td>
                    <td>{appointment.customerName}</td>
                    <td>{appointment.serviceName}</td>
                    <td>{appointment.providerId}</td>
                    <td>{appointment.appointmentDate}</td>
                    <td>
                      {appointment.startTime} - {appointment.endTime}
                    </td>
                    <td>
                      <span
                        className={`appointment-status ${appointment.status.toLowerCase()}`}
                      >
                        {appointment.status}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

export default AdminAppointments;
