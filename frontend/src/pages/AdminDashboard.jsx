import { useEffect, useState } from "react";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import "./AdminDashboard.css";
import { Link } from "react-router-dom";

function AdminDashboard() {
  const [stats, setStats] = useState({
    users: 0,
    providers: 0,
    services: 0,
    appointments: 0,
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadDashboard() {
      try {
        const results = await Promise.all([
          api.get("/users"),
          api.get("/providers"),
          api.get("/services"),
          api.get("/appointments"),
        ]);

        setStats({
          users: Array.isArray(results[0].data) ? results[0].data.length : 0,
          providers: Array.isArray(results[1].data)
            ? results[1].data.length
            : 0,
          services: Array.isArray(results[2].data) ? results[2].data.length : 0,
          appointments: Array.isArray(results[3].data)
            ? results[3].data.length
            : 0,
        });
      } catch (err) {
        setError(
          err.response?.data?.message ||
            "Unable to load dashboard information. Please check your admin login.",
        );
      } finally {
        setLoading(false);
      }
    }

    loadDashboard();
  }, []);

  return (
    <div className="admin-dashboard">
      <header className="admin-header">
        <div>
          <h1>Admin Dashboard</h1>
          <p>Manage your appointment booking system</p>
        </div>

        <div className="admin-header-actions">
          <Link to="/admin-users" className="admin-nav-button">
            Manage Users
          </Link>

          <Link to="/admin-providers" className="admin-nav-button">
            Manage Providers
          </Link>

          <Link to="/admin-services" className="admin-nav-button">
            Manage Services
          </Link>

          <Link to="/admin-appointments" className="admin-nav-button">
            Manage Appointments
          </Link>

          <LogoutButton />
        </div>
      </header>

      {loading && <p>Loading dashboard...</p>}

      {error && <p className="admin-error">{error}</p>}

      {!loading && !error && (
        <>
          <h2>System Overview</h2>

          <div className="admin-stats">
            <div className="admin-stat-card">
              <h3>Total Users</h3>
              <p>{stats.users}</p>
            </div>

            <div className="admin-stat-card">
              <h3>Total Providers</h3>
              <p>{stats.providers}</p>
            </div>

            <div className="admin-stat-card">
              <h3>Total Services</h3>
              <p>{stats.services}</p>
            </div>

            <div className="admin-stat-card">
              <h3>Total Appointments</h3>
              <p>{stats.appointments}</p>
            </div>
          </div>
        </>
      )}
    </div>
  );
}

export default AdminDashboard;
