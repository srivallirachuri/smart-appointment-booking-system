import { useEffect, useState } from "react";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import { Link } from "react-router-dom";
import "./AdminUsers.css";

function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  async function loadUsers() {
    try {
      setLoading(true);
      const response = await api.get("/users");
      setUsers(response.data);
      setError("");
    } catch (err) {
      setError("Unable to load users.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadUsers();
  }, []);

  async function toggleUserStatus(user) {
    const action = user.active ? "deactivate" : "activate";

    if (!window.confirm(`Are you sure you want to ${action} ${user.name}?`)) {
      return;
    }

    try {
      await api.put(`/users/${user.userId}/${action}`);
      setMessage(`User ${user.name} ${action}d successfully.`);
      setError("");
      await loadUsers();
    } catch (err) {
      setError(err.response?.data?.message || "Unable to update user status.");
      setMessage("");
    }
  }

  return (
    <div className="admin-users-page">
      <header className="admin-users-header">
        <div>
          <h1>User Management</h1>
          <p>View and manage registered customer and provider accounts.</p>
        </div>
        <LogoutButton />
      </header>

      <Link to="/admin-dashboard" className="admin-back-link">
        Back to Dashboard
      </Link>

      {message && <p className="admin-success">{message}</p>}
      {error && <p className="admin-error">{error}</p>}

      {loading ? (
        <p>Loading users...</p>
      ) : (
        <div className="admin-users-table-wrapper">
          <table className="admin-users-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>

            <tbody>
              {users.length === 0 ? (
                <tr>
                  <td colSpan="6">No users found.</td>
                </tr>
              ) : (
                users.map((user) => (
                  <tr key={user.userId}>
                    <td>{user.userId}</td>
                    <td>{user.name}</td>
                    <td>{user.email}</td>
                    <td>{user.role}</td>
                    <td>
                      <span
                        className={
                          user.active ? "active-status" : "inactive-status"
                        }
                      >
                        {user.active ? "Active" : "Inactive"}
                      </span>
                    </td>
                    <td>
                      {user.role === "ADMIN" ? (
                        <span>Protected</span>
                      ) : (
                        <button
                          className={
                            user.active
                              ? "deactivate-button"
                              : "activate-button"
                          }
                          onClick={() => toggleUserStatus(user)}
                        >
                          {user.active ? "Deactivate" : "Activate"}
                        </button>
                      )}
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

export default AdminUsers;
