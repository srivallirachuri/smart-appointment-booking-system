import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import "./AdminProviders.css";

function AdminProviders() {
  const [providers, setProviders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadProviders() {
      try {
        const response = await api.get("/providers");
        setProviders(response.data);
      } catch (err) {
        setError(err.response?.data?.message || "Unable to load providers.");
      } finally {
        setLoading(false);
      }
    }

    loadProviders();
  }, []);

  return (
    <div className="admin-providers-page">
      <header className="admin-providers-header">
        <div>
          <h1>Provider Management</h1>
          <p>View all registered service providers.</p>
        </div>
        <LogoutButton />
      </header>

      <Link to="/admin-dashboard" className="admin-back-link">
        Back to Dashboard
      </Link>

      <div className="provider-summary">
        <h2>Registered Providers</h2>
        <span>Total: {providers.length}</span>
      </div>

      {loading && <p>Loading providers...</p>}

      {error && <p className="admin-error">{error}</p>}

      {!loading && !error && (
        <div className="admin-providers-table-wrapper">
          <table className="admin-providers-table">
            <thead>
              <tr>
                <th>Provider ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Category</th>
                <th>Experience</th>
              </tr>
            </thead>

            <tbody>
              {providers.length === 0 ? (
                <tr>
                  <td colSpan="5">No providers registered.</td>
                </tr>
              ) : (
                providers.map((provider) => (
                  <tr key={provider.providerId}>
                    <td>{provider.providerId}</td>
                    <td>{provider.providerName}</td>
                    <td>{provider.email}</td>
                    <td>{provider.categoryName}</td>
                    <td>{provider.experience} years</td>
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

export default AdminProviders;
