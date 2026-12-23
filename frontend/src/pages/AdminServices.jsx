import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import "./AdminServices.css";

function AdminServices() {
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadServices() {
      try {
        const response = await api.get("/services");
        setServices(response.data);
      } catch (err) {
        setError("Unable to load services.");
      } finally {
        setLoading(false);
      }
    }

    loadServices();
  }, []);

  return (
    <div className="admin-services-page">
      <header className="admin-services-header">
        <div>
          <h1>Service Management</h1>
          <p>View all services available in the booking system.</p>
        </div>
        <LogoutButton />
      </header>

      <Link to="/admin-dashboard" className="admin-back-link">
        Back to Dashboard
      </Link>

      <div className="admin-services-summary">
        <h2>Available Services</h2>
        <span>Total Services: {services.length}</span>
      </div>

      {loading && <p>Loading services...</p>}

      {error && <p className="admin-error">{error}</p>}

      {!loading && !error && (
        <div className="admin-services-table-wrapper">
          <table className="admin-services-table">
            <thead>
              <tr>
                <th>Service ID</th>
                <th>Service Name</th>
                <th>Provider ID</th>
                <th>Description</th>
                <th>Price</th>
                <th>Duration</th>
              </tr>
            </thead>

            <tbody>
              {services.length === 0 ? (
                <tr>
                  <td colSpan="6">No services found.</td>
                </tr>
              ) : (
                services.map((service) => (
                  <tr key={service.serviceId}>
                    <td>{service.serviceId}</td>
                    <td>{service.serviceName}</td>
                    <td>{service.providerId}</td>
                    <td>{service.description || "—"}</td>
                    <td>₹{service.price}</td>
                    <td>{service.durationMinutes} minutes</td>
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

export default AdminServices;
